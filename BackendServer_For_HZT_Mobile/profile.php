<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $db = new Database();
    $pdo = $db->connect();
    $data = json_decode(file_get_contents('php://input'), true);

    $email = trim($data['email'] ?? '');
    $current_password = $data['current_password'] ?? '';
    $new_password = $data['new_password'] ?? null;
    $weight = isset($data['weight']) ? floatval($data['weight']) : null;
    $height = isset($data['height']) ? floatval($data['height']) : null;

    if (!$email) {
        echo json_encode(['status' => 'error', 'message' => 'Email is required.']);
        exit;
    }

    // Find user by email
    $stmt = $pdo->prepare('SELECT id, password FROM user WHERE email = ?');
    $stmt->execute([$email]);
    $user = $stmt->fetch();
    if (!$user) {
        echo json_encode(['status' => 'error', 'message' => 'User not found.']);
        exit;
    }

    // Password update logic (only if new_password is provided)
    if ($new_password !== null && $new_password !== '') {
        if (!$current_password) {
            echo json_encode(['status' => 'error', 'message' => 'Current password is required to change password.']);
            exit;
        }
        if (!password_verify($current_password, $user['password'])) {
            echo json_encode(['status' => 'error', 'message' => 'Current password is incorrect.']);
            exit;
        }
        $hashed_new_password = password_hash($new_password, PASSWORD_DEFAULT);
        $update = $pdo->prepare('UPDATE user SET password = ? WHERE id = ?');
        $update->execute([$hashed_new_password, $user['id']]);
    }

    // Update weight and height
    $updateFields = [];
    $params = [];
    if ($weight !== null) {
        $updateFields[] = 'weight = ?';
        $params[] = $weight;
    }
    if ($height !== null) {
        $updateFields[] = 'height = ?';
        $params[] = $height;
    }
    if (!empty($updateFields)) {
        $params[] = $user['id'];
        $sql = 'UPDATE user SET ' . implode(', ', $updateFields) . ' WHERE id = ?';
        $update = $pdo->prepare($sql);
        try {
            $update->execute($params);
        } catch (Exception $e) {
            echo json_encode(['status' => 'error', 'message' => 'Failed to update profile.']);
            exit;
        }
    }

    echo json_encode(['status' => 'success', 'message' => 'User profile updated successfully.']);
}
?>