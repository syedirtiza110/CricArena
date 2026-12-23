<?php
// XAMPP defaults. Change these only if your local MySQL credentials are different.
$DB_HOST = '127.0.0.1';
$DB_NAME = 'cricarena_db';
$DB_USER = 'root';
$DB_PASS = '';

try {
    $pdo = new PDO(
        "mysql:host={$DB_HOST};dbname={$DB_NAME};charset=utf8mb4",
        $DB_USER,
        $DB_PASS,
        [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false
        ]
    );
} catch (PDOException $e) {
    http_response_code(500);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode([
        'success' => false,
        'message' => 'Database connection failed. Start MySQL and import database/cricarena_db.sql. Check php_api/config.php credentials.'
    ], JSON_UNESCAPED_UNICODE);
    error_log('CricArena database connection failed: ' . $e->getMessage());
    exit;
}
