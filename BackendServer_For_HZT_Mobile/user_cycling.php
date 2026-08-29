<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

$db = new Database();
$pdo = $db->connect();

switch ($_SERVER['REQUEST_METHOD']) {
    case 'GET':
        $user_id = $_GET['user_id'] ?? null;
        if (!$user_id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing user_id']);
            exit;
        }
        $stmt = $pdo->prepare('SELECT * FROM user_cycling WHERE user_id = ?');
        $stmt->execute([$user_id]);
        $cycles = $stmt->fetchAll();
        echo json_encode(['status' => 'success', 'cycles' => $cycles]);
        break;

    case 'POST':
        $input = json_decode(file_get_contents('php://input'), true);
        $user_id = $input['user_id'] ?? null;
        $distance_km = $input['distance_km'] ?? null;
        $duration_min = $input['duration_min'] ?? null;
        $calorie_burned_kcal = $input['calorie_burned_kcal'] ?? null;
        $recorded_at = $input['recorded_at'] ?? date('Y-m-d H:i:s');
        if (!$user_id || !$distance_km || !$duration_min || !$calorie_burned_kcal) {
            echo json_encode(['status' => 'error', 'message' => 'Missing required fields']);
            exit;
        }
        $stmt = $pdo->prepare('INSERT INTO user_cycling (user_id, distance_km, duration_min, calorie_burned_kcal, recorded_at) VALUES (?, ?, ?, ?, ?)');
        $stmt->execute([$user_id, $distance_km, $duration_min, $calorie_burned_kcal, $recorded_at]);
        echo json_encode(['status' => 'success', 'message' => 'Cycling record created']);
        break;

    case 'PUT':
        $input = json_decode(file_get_contents('php://input'), true);
        $id = $input['id'] ?? null;
        $distance_km = $input['distance_km'] ?? null;
        $duration_min = $input['duration_min'] ?? null;
        $calorie_burned_kcal = $input['calorie_burned_kcal'] ?? null;
        $recorded_at = $input['recorded_at'] ?? null;
        if (!$id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing cycling id']);
            exit;
        }
        $stmt = $pdo->prepare('UPDATE user_cycling SET distance_km = ?, duration_min = ?, calorie_burned_kcal = ?, recorded_at = ? WHERE id = ?');
        $stmt->execute([$distance_km, $duration_min, $calorie_burned_kcal, $recorded_at, $id]);
        echo json_encode(['status' => 'success', 'message' => 'Cycling record updated']);
        break;

    case 'DELETE':
        $input = json_decode(file_get_contents('php://input'), true);
        $id = $input['id'] ?? null;
        if (!$id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing cycling id']);
            exit;
        }
        $stmt = $pdo->prepare('DELETE FROM user_cycling WHERE id = ?');
        $stmt->execute([$id]);
        echo json_encode(['status' => 'success', 'message' => 'Cycling record deleted']);
        break;
}
?>