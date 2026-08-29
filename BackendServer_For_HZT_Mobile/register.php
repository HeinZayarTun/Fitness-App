<?php
header('Content-Type: application/json');
require_once 'mydbconfig.php';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $db = new Database();
    $pdo = $db->connect();
    $input = json_decode(file_get_contents('php://input'), true);

    $username = trim($input['username'] ?? '');
    $email    = trim($input['email'] ?? '');
    $password = $input['password'] ?? '';
    $height   = isset($input['height']) ? floatval($input['height']) : 0.00;
    $weight   = isset($input['weight']) ? floatval($input['weight']) : 0.00;

    if (!$username || !$email || !$password) {
        echo json_encode(['status' => 'error', 'message' => 'Missing required fields.']);
        exit;
    }

    // Check if email already exists
    $stmt = $pdo->prepare('SELECT id FROM user WHERE email = ?');
    $stmt->execute([$email]);
    if ($stmt->fetch()) {
        echo json_encode(['status' => 'error', 'message' => 'Email already registered.']);
        exit;
    }

    // Hash the password
    $hash = password_hash($password, PASSWORD_DEFAULT);

    // Insert new user without verification_code
    $stmt = $pdo->prepare(
        'INSERT INTO user (username, email, password, height, weight) VALUES (?, ?, ?, ?, ?)'
    );
    try {
        $stmt->execute([$username, $email, $hash, $height, $weight]);
        echo json_encode(['status' => 'success', 'message' => 'Registration successful.']);
    } catch (Exception $e) {
        echo json_encode(['status' => 'error', 'message' => 'Registration failed.']);
    }
}
?>