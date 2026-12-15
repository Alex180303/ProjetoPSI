<?php
// Tells the app that the answer is JSON
header("Content-Type: application/json; charset=utf-8");

// Helper: sends the answer to the app and stops the script
function responder($dados) {
    echo json_encode($dados);
    exit;
}

// Receives what the app sent (if something is missing, it becomes empty text)
$email = trim($_POST["email"] ?? "");
$password = $_POST["password"] ?? "";

if ($email === "" || $password === "") {
    responder(["success" => false, "message" => "Preencha todos os campos"]);
}

try {
    require "config.php";

    // status = 10 means "active account" (that is how the `user` table works)
    $stmt = $conn->prepare("SELECT username, nome, email, password_hash FROM `user` WHERE email = ? AND status = 10");
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();
} catch (Exception $e) {
    responder(["success" => false, "message" => "Erro na base de dados"]);
}

// Compares the typed password with the encrypted one in the database
if ($user && password_verify($password, $user["password_hash"])) {
    // If the user has no "nome", the username is used instead
    $nome = $user["nome"] ?: $user["username"];
    responder(["success" => true, "nome" => $nome, "email" => $user["email"]]);
}

responder(["success" => false, "message" => "Email ou password errados"]);
