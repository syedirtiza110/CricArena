# CricArena Live Scoring Guide

## Open the scoring screen
1. Start Apache and MySQL in XAMPP.
2. Make sure `cricarena_api/api.php` responds successfully in the browser.
3. Run CricArena and sign in.
4. Choose **Live Scoring** from the left navigation.

## Start a live match
1. Select a scheduled, incomplete match.
2. Set the match's custom overs (1–50).
3. Enter exactly 11 unique names for Team A and 11 for Team B, separated by commas.
4. Click **Start Live Match**.
5. Select the striker, non-striker and bowler.

## Record deliveries
- `0`, `1`, `2`, `3`, `4`, `6`: record a legal delivery and batter runs.
- `Wide`: records one extra run and does not add a legal ball.
- `No Ball`: records one extra run and does not add a legal ball.
- `Wicket`: records a legal wicket delivery.
- `Undo Ball`: removes the latest recorded delivery and recalculates the session scorecard.

The batting table calculates runs, balls, fours, sixes and strike rate. The bowling table calculates overs, runs, wickets and economy. Legal balls determine the over display.

## Finish the match
Click **Finish & Save Result**, then enter the second team's final runs. CricArena saves the final team scores using the existing PHP API and updates the match result/points table after the dashboard refreshes.

## Current scope / limitations
- Playing XI names and ball-by-ball details are held in memory for the current live-scoring window. The final team scores and winner are saved to the existing MySQL `matches` table through the current API.
- Player profiles, ball-by-ball event history, innings two delivery entry, dismissal types, and persistent per-player statistics are not yet stored in MySQL.
- The Wide and No Ball buttons currently add one extra run each. Use the available scoring controls as a simple academic demonstration; advanced cricket-law edge cases (penalty runs, run-outs, byes/leg-byes attribution, free hits, retired hurt, etc.) are not modelled.
- The application has been compiled with the installed Java compiler and built with Ant. GUI behaviour should still be exercised on the user's Windows/NetBeans/XAMPP setup.
