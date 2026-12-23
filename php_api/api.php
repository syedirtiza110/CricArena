<?php
// Keep PHP notices/warnings out of the JSON response consumed by the Java client.
ini_set('display_errors', '0');
ini_set('log_errors', '1');
error_reporting(E_ALL);

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

if (($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'OPTIONS') {
    http_response_code(204);
    exit;
}

require_once __DIR__ . '/config.php';

// Opening api.php in a browser gives a simple health response for XAMPP setup checks.
if (($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'GET') {
    echo json_encode([
        'success' => true,
        'message' => 'CricArena PHP API and database connection are working.',
        'data' => ['api' => 'online', 'database' => 'connected']
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

function reply($ok, $message, $data = null) {
    echo json_encode(['success' => $ok, 'message' => $message, 'data' => $data], JSON_UNESCAPED_UNICODE);
    exit;
}
function input_data() {
    $raw = file_get_contents('php://input');
    $data = json_decode($raw, true);
    return is_array($data) ? $data : $_POST;
}
function require_user($pdo, $data) {
    $token = trim($data['token'] ?? '');
    if ($token === '') reply(false, 'Please log in first.');
    $stmt = $pdo->prepare('SELECT u.id, u.full_name, u.username FROM auth_tokens t JOIN users u ON u.id=t.user_id WHERE t.token_hash=?');
    $stmt->execute([hash('sha256', $token)]);
    $user = $stmt->fetch();
    if (!$user) reply(false, 'Your login session has expired. Please log in again.');
    return $user;
}
$data = input_data();
$action = $data['action'] ?? '';

try {
    switch ($action) {
        case 'register':
            $name = trim($data['full_name'] ?? '');
            $username = trim($data['username'] ?? '');
            $email = trim($data['email'] ?? '');
            $password = $data['password'] ?? '';
            if ($name === '' || $username === '' || $email === '' || $password === '') reply(false, 'Complete all registration fields.');
            if (!filter_var($email, FILTER_VALIDATE_EMAIL)) reply(false, 'Enter a valid email address.');
            if (strlen($password) < 8) reply(false, 'Password must contain at least 8 characters.');
            if (!preg_match('/^[A-Za-z0-9_]{3,50}$/', $username)) reply(false, 'Username must be 3-50 characters and use letters, numbers or underscore.');
            $stmt = $pdo->prepare('INSERT INTO users(full_name,username,email,password_hash) VALUES(?,?,?,?)');
            try { $stmt->execute([$name, $username, $email, password_hash($password, PASSWORD_DEFAULT)]); }
            catch (PDOException $e) { if ($e->getCode() === '23000') reply(false, 'Username or email is already registered.'); throw $e; }
            reply(true, 'Account created successfully. You can now log in.');

        case 'login':
            $login = trim($data['username'] ?? '');
            $password = $data['password'] ?? '';
            $stmt = $pdo->prepare('SELECT id, full_name, username, password_hash FROM users WHERE username=? OR email=? LIMIT 1');
            $stmt->execute([$login, $login]);
            $user = $stmt->fetch();
            if (!$user || !password_verify($password, $user['password_hash'])) reply(false, 'Invalid username/email or password.');
            $token = bin2hex(random_bytes(32));
            $insert = $pdo->prepare('INSERT INTO auth_tokens(user_id,token_hash) VALUES(?,?)');
            $insert->execute([$user['id'], hash('sha256', $token)]);
            reply(true, 'Login successful.', ['token' => $token, 'full_name' => $user['full_name'], 'username' => $user['username']]);

        case 'logout':
            require_user($pdo, $data);
            $stmt = $pdo->prepare('DELETE FROM auth_tokens WHERE token_hash=?');
            $stmt->execute([hash('sha256', $data['token'])]);
            reply(true, 'Logged out successfully.');

        case 'get_data':
            require_user($pdo, $data);
            $teams = $pdo->query('SELECT id, team_name AS name, captain_name AS captain, country FROM teams ORDER BY id')->fetchAll();
            $matches = $pdo->query("SELECT m.id, a.team_name AS team_a, b.team_name AS team_b, DATE_FORMAT(m.match_date,'%d-%m-%Y') AS match_date, m.match_time, m.score_a, m.score_b, m.winner, m.status FROM matches m JOIN teams a ON a.id=m.team_a_id JOIN teams b ON b.id=m.team_b_id ORDER BY m.id")->fetchAll();
            $undoHistory = $pdo->query('SELECT id, match_id FROM result_undo ORDER BY id')->fetchAll();
            reply(true, 'Tournament data loaded.', ['teams' => $teams, 'matches' => $matches, 'undo_history' => $undoHistory]);

        case 'add_team':
            require_user($pdo, $data);
            $name=trim($data['name'] ?? ''); $captain=trim($data['captain'] ?? ''); $country=trim($data['country'] ?? '');
            if ($name==='' || $captain==='' || $country==='') reply(false, 'Complete all team details.');
            try { $stmt=$pdo->prepare('INSERT INTO teams(team_name,captain_name,country) VALUES(?,?,?)'); $stmt->execute([$name,$captain,$country]); }
            catch(PDOException $e) { if($e->getCode()==='23000') reply(false,'A team with this name already exists.'); throw $e; }
            reply(true,'Team registered successfully.',['team_id'=>(int)$pdo->lastInsertId()]);

        case 'delete_team':
            require_user($pdo, $data);
            $id=(int)($data['team_id'] ?? 0);
            $check=$pdo->prepare('SELECT COUNT(*) FROM matches WHERE team_a_id=? OR team_b_id=?'); $check->execute([$id,$id]);
            if ((int)$check->fetchColumn()>0) reply(false,'This team has match records. Delete its matches first.');
            $stmt=$pdo->prepare('DELETE FROM teams WHERE id=?'); $stmt->execute([$id]);
            reply($stmt->rowCount()>0, $stmt->rowCount()>0?'Team deleted.':'Team not found.');

        case 'schedule_match':
            require_user($pdo, $data);
            $a=(int)($data['team_a_id'] ?? 0); $b=(int)($data['team_b_id'] ?? 0); $date=trim($data['date'] ?? ''); $time=trim($data['time'] ?? '');
            if ($a<1 || $b<1 || $a===$b || $date==='' || $time==='') reply(false,'Enter two different teams, date and time.');
            $stmt=$pdo->prepare("INSERT INTO matches(team_a_id,team_b_id,match_date,match_time) VALUES(?,?,STR_TO_DATE(?,'%d-%m-%Y'),?)");
            $stmt->execute([$a,$b,$date,$time]);
            reply(true,'Match scheduled successfully.',['match_id'=>(int)$pdo->lastInsertId()]);

        case 'delete_match':
            require_user($pdo, $data);
            $id=(int)($data['match_id'] ?? 0);
            $stmt=$pdo->prepare('DELETE FROM matches WHERE id=?'); $stmt->execute([$id]);
            reply($stmt->rowCount()>0,$stmt->rowCount()>0?'Match deleted.':'Match not found.');

        case 'save_result':
            require_user($pdo, $data);
            $id=(int)($data['match_id'] ?? 0); $a=(int)($data['score_a'] ?? -1); $b=(int)($data['score_b'] ?? -1);
            if($id<1 || $a<0 || $b<0) reply(false,'Enter valid non-negative scores.');
            $pdo->beginTransaction();
            $q=$pdo->prepare('SELECT m.*,a.team_name AS name_a,b.team_name AS name_b FROM matches m JOIN teams a ON a.id=m.team_a_id JOIN teams b ON b.id=m.team_b_id WHERE m.id=? FOR UPDATE');
            $q->execute([$id]); $match=$q->fetch();
            if(!$match || $match['status']==='Completed') { $pdo->rollBack(); reply(false,'Match not found or already completed.'); }
            $hist=$pdo->prepare('INSERT INTO result_undo(match_id,old_score_a,old_score_b,old_winner,old_status) VALUES(?,?,?,?,?)');
            $hist->execute([$id,$match['score_a'],$match['score_b'],$match['winner'],$match['status']]);
            $winner=$a>$b?$match['name_a']:($b>$a?$match['name_b']:'Tie');
            $upd=$pdo->prepare("UPDATE matches SET score_a=?,score_b=?,winner=?,status='Completed' WHERE id=?"); $upd->execute([$a,$b,$winner,$id]);
            $pdo->commit(); reply(true,'Match result saved.',['winner'=>$winner]);

        case 'undo_result':
            require_user($pdo, $data);
            $pdo->beginTransaction();
            $q=$pdo->query('SELECT * FROM result_undo ORDER BY id DESC LIMIT 1 FOR UPDATE'); $old=$q->fetch();
            if(!$old) { $pdo->rollBack(); reply(false,'There is no result to undo.'); }
            $upd=$pdo->prepare('UPDATE matches SET score_a=?,score_b=?,winner=?,status=? WHERE id=?');
            $upd->execute([$old['old_score_a'],$old['old_score_b'],$old['old_winner'],$old['old_status'],$old['match_id']]);
            $del=$pdo->prepare('DELETE FROM result_undo WHERE id=?'); $del->execute([$old['id']]);
            $pdo->commit(); reply(true,'Last result was undone.');

        default:
            reply(false, 'Unknown API action.');
    }
} catch (Throwable $e) {
    if ($pdo->inTransaction()) $pdo->rollBack();
    http_response_code(500);
    reply(false, 'Server error. Check the PHP error log for details.');
}
