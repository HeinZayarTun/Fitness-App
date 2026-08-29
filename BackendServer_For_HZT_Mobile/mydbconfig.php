<?php
class Database {
    private $host = 'localhost';
    private $db   = 'mobileapphzt';
    private $user = 'root';
    private $pass = '';
    private $charset = 'utf8mb4';
    private $pdo = null;

    public function connect() {
        if ($this->pdo === null) {
            $dsn = "mysql:host={$this->host};dbname={$this->db};charset={$this->charset}";
            try {
                $this->pdo = new PDO(
                    $dsn,
                    $this->user,
                    $this->pass,
                    [
                        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                        PDO::ATTR_EMULATE_PREPARES => false,
                    ]
                );
            } catch (PDOException $e) {
                http_response_code(500);
                echo json_encode(['status' => 'error', 'message' => 'Database connection failed.']);
                exit;
            }
        }
        return $this->pdo;
    }
}
?>