<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $db = new Database();
    $pdo = $db->connect();
    $input = json_decode(file_get_contents('php://input'), true);

    $identifier = $input['email'] ?? $input['username'] ?? '';
    $password   = $input['password'] ?? '';

    if (!$identifier || !$password) {
        echo json_encode(['status' => 'error', 'message' => 'Missing credentials.']);
        exit;
    }

    // Determine if identifier is email or username
    if (filter_var($identifier, FILTER_VALIDATE_EMAIL)) {
        $stmt = $pdo->prepare('SELECT id, username, email, password, verification_code, is_verified, height, weight FROM user WHERE email = ?');
    } else {
        $stmt = $pdo->prepare('SELECT id, username, email, password, verification_code, is_verified, height, weight FROM user WHERE username = ?');
    }
    $stmt->execute([$identifier]);
    $user = $stmt->fetch();

    if ($user && password_verify($password, $user['password'])) {
        // Generate a new verification code
        $verification_code = bin2hex(random_bytes(8));
        $update = $pdo->prepare('UPDATE user SET verification_code = ?, is_verified = 1 WHERE id = ?');
        $update->execute([$verification_code, $user['id']]);

        echo json_encode([
            'status' => 'success',
            'verification_code' => $verification_code,
            'user' => [
                'id'       => $user['id'],
                'username' => $user['username'],
                'email'    => $user['email'],
                'height'   => $user['height'],
                'weight'   => $user['weight'],
                'is_verified' => 1
            ]
        ]);
    } else {
        echo json_encode(['status' => 'error', 'message' => 'Invalid credentials.']);
    }
}
?>