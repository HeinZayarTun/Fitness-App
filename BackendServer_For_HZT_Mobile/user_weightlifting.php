<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

$db = new Database();
$pdo = $db->connect();

$response = ['status' => 'error', 'message' => ''];

try {
    switch ($_SERVER['REQUEST_METHOD']) {
        case 'GET':
            $user_id = $_GET['user_id'] ?? null;
            if (!$user_id) {
                $response['message'] = 'Missing user_id';
                break;
            }
            $stmt = $pdo->prepare('SELECT * FROM user_weightlifting WHERE user_id = ?');
            $stmt->execute([$user_id]);
            $lifts = $stmt->fetchAll(PDO::FETCH_ASSOC);
            $response = ['status' => 'success', 'lifts' => $lifts];
            break;

        case 'POST':
            $input = json_decode(file_get_contents('php://input'), true);
            if (json_last_error() !== JSON_ERROR_NONE) {
                $response['message'] = 'Invalid JSON input';
                break;
            }

            $requiredFields = ['user_id', 'duration_min', 'sets', 'reps', 'weight_kg', 'calorie_burned_kcal'];
            foreach ($requiredFields as $field) {
                if (!isset($input[$field])) {
                    $response['message'] = "Missing required field: $field";
                    break 2;
                }
            }

            // Validate input values
            if ($input['duration_min'] <= 0) {
                $response['message'] = 'Duration must be positive';
                break;
            }
            if ($input['sets'] <= 0) {
                $response['message'] = 'Sets must be positive';
                break;
            }
            if ($input['reps'] <= 0) {
                $response['message'] = 'Reps must be positive';
                break;
            }
            if ($input['weight_kg'] <= 0) {
                $response['message'] = 'Weight must be positive';
                break;
            }

            $stmt = $pdo->prepare('INSERT INTO user_weightlifting 
                (user_id, duration_min, sets, reps, weight_kg, calorie_burned_kcal, recorded_at) 
                VALUES (?, ?, ?, ?, ?, ?, ?)');
            
            $recorded_at = $input['recorded_at'] ?? date('Y-m-d H:i:s');
            
            $success = $stmt->execute([
                $input['user_id'],
                $input['duration_min'],
                $input['sets'],
                $input['reps'],
                $input['weight_kg'],
                $input['calorie_burned_kcal'],
                $recorded_at
            ]);

            if ($success) {
                $response = ['status' => 'success', 'message' => 'Weightlifting record created'];
            } else {
                $response['message'] = 'Failed to create record';
            }
            break;
    case 'PUT':
        $input = json_decode(file_get_contents('php://input'), true);
        $id = $input['id'] ?? null;
        $duration_min = $input['duration_min'] ?? null;
        $sets = $input['sets'] ?? null;
        $reps = $input['reps'] ?? null;
        $weight_kg = $input['weight_kg'] ?? null;
        $calorie_burned_kcal = $input['calorie_burned_kcal'] ?? null;
        $recorded_at = $input['recorded_at'] ?? null;
        if (!$id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing weightlifting id']);
            exit;
        }
        $stmt = $pdo->prepare('UPDATE user_weightlifting SET duration_min = ?, sets = ?, reps = ?, weight_kg = ?, calorie_burned_kcal = ?, recorded_at = ? WHERE id = ?');
        $stmt->execute([$duration_min, $sets, $reps, $weight_kg, $calorie_burned_kcal, $recorded_at, $id]);
        echo json_encode(['status' => 'success', 'message' => 'Weightlifting record updated']);
        break;

    case 'DELETE':
        $input = json_decode(file_get_contents('php://input'), true);
        $id = $input['id'] ?? null;
        if (!$id) {
            echo json_encode(['status' => 'error', 'message' => 'Missing weightlifting id']);
            exit;
        }
        $stmt = $pdo->prepare('DELETE FROM user_weightlifting WHERE id = ?');
        $stmt->execute([$id]);
        echo json_encode(['status' => 'success', 'message' => 'Weightlifting record deleted']);
        break;

    default:
        echo json_encode(['status' => 'error', 'message' => 'Invalid request method']);
        break;
    }
} catch (PDOException $e) {
    $response['message'] = 'Database error: ' . $e->getMessage();
} catch (Exception $e) {
    $response['message'] = 'Server error: ' . $e->getMessage();
}

echo json_encode($response);