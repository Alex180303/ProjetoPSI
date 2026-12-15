<?php
// Tells the app that the answer is JSON
header("Content-Type: application/json; charset=utf-8");

// Receives what the app sent (if something is missing, it becomes empty text)
$username = $_POST["username"] ?? "";
$nome     = $_POST["nome"] ?? "";
$email    = $_POST["email"] ?? "";
$password = $_POST["password"] ?? "";

// Helper: sends the answer to the app and stops the script
function responder($sucesso, $mensagem) {
    echo json_encode(["success" => $sucesso, "message" => $mensagem]);
    exit;
}

// 1. Check the data
if ($username == "" || $nome == "" || $email == "" || strlen($password) < 5) {
    responder(false, "Preencha todos os campos");
}

try {
    // 2. Connect to the database
    require "config.php";

    // 3. Does this email or username already exist? (the ? are filled in safely)
    $stmt = $conn->prepare("SELECT id FROM `user` WHERE email = ? OR username = ?");
    $stmt->bind_param("ss", $email, $username);
    $stmt->execute();
    if ($stmt->get_result()->num_rows > 0) {
        responder(false, "Email ou username já existe");
    }

    // 4. Values that the `user` table also needs
    $hash = password_hash($password, PASSWORD_DEFAULT); // encrypted password
    $authKey = bin2hex(random_bytes(16));               // random text, 32 characters
    $agora = time();                                    // current date as a number
    $status = 10;                                       // 10 = active account

    // 5. Save the new user
    $stmt = $conn->prepare("INSERT INTO `user` (username, nome, email, password_hash, auth_key, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("sssssiii", $username, $nome, $email, $hash, $authKey, $status, $agora, $agora);
    $stmt->execute();
} catch (Exception $e) {
    responder(false, "Erro na base de dados");
}

// 6. Everything went well
responder(true, "Conta criada");
