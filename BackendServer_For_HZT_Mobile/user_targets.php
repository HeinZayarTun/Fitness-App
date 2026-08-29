<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

$db = new Database();
$pdo = $db->connect();

switch ($_SERVER['REQUEST_METHOD']) {
    case 'GET':
        // Get all targets for a user (by user_id)
        $user_id = $_GET['user_id'] ?? null;
        if (!$user_id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing user_id']);
            exit;
        }
        $stmt = $pdo->prepare('SELECT * FROM targets WHERE user_id = ?');
        $stmt->execute([$user_id]);
        $targets = $stmt->fetchAll();
        echo json_encode(['status' => 'success', 'targets' => $targets]);
        break;

    case 'POST':
        // Create a new target
        $input = json_decode(file_get_contents('php://input'), true);
        $user_id = $input['user_id'] ?? null;
        $target_kcal_burned = $input['target_kcal_burned'] ?? null;
        $start_date = $input['start_date'] ?? null;
        $end_date = $input['end_date'] ?? null;
        if (!$user_id || !$target_kcal_burned || !$start_date || !$end_date) {
            echo json_encode(['status' => 'error', 'message' => 'Missing required fields']);
            exit;
        }
        $stmt = $pdo->prepare('INSERT INTO targets (user_id, target_kcal_burned, start_date, end_date) VALUES (?, ?, ?, ?)');
        $stmt->execute([$user_id, $target_kcal_burned, $start_date, $end_date]);
        echo json_encode(['status' => 'success', 'message' => 'Target created']);
        break;

    case 'PUT':
        // Update a target
        $input = json_decode(file_get_contents('php://input'), true);
        $id = $input['id'] ?? null;
        $target_kcal_burned = $input['target_kcal_burned'] ?? null;
        $start_date = $input['start_date'] ?? null;
        $end_date = $input['end_date'] ?? null;
        if (!$id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing target id']);
            exit;
        }
        $stmt = $pdo->prepare('UPDATE targets SET target_kcal_burned = ?, start_date = ?, end_date = ? WHERE id = ?');
        $stmt->execute([$target_kcal_burned, $start_date, $end_date, $id]);
        echo json_encode(['status' => 'success', 'message' => 'Target updated']);
        break;

    case 'DELETE':
        // Delete a target
        $input = json_decode(file_get_contents('php://input'), true);
        $id = $input['id'] ?? null;
        if (!$id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing target id']);
            exit;
        }
        $stmt = $pdo->prepare('DELETE FROM targets WHERE id = ?');
        $stmt->execute([$id]);
        echo json_encode(['status' => 'success', 'message' => 'Target deleted']);
        break;
}
?>