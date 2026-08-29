<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $input = json_decode(file_get_contents('php://input'), true);
    $verification_code = $input['verification_code'] ?? '';

    if (!$verification_code) {
        echo json_encode(['status' => 'error', 'message' => 'Missing verification code.']);
        exit;
    }

    $db = new Database();
    $pdo = $db->connect();

    // Find user by verification_code
    $stmt = $pdo->prepare('SELECT id FROM user WHERE verification_code = ?');
    $stmt->execute([$verification_code]);
    $user = $stmt->fetch();

    if ($user) {
        // Invalidate the verification_code and set is_verified to 0
        $new_code = '';
        $update = $pdo->prepare('UPDATE user SET verification_code = ?, is_verified = 0 WHERE id = ?');
        $update->execute([$new_code, $user['id']]);
        echo json_encode(['status' => 'success', 'message' => 'Logged out successfully.']);
    } else {
        echo json_encode(['status' => 'error', 'message' => 'Invalid verification code.']);
    }
    }
?>