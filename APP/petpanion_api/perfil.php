<?php
// perfil.php: atualiza o nome do utilizador
header("Content-Type: application/json; charset=utf-8");

$email = trim($_POST["email"] ?? "");
$nome  = trim($_POST["nome"] ?? "");

function responder($sucesso, $mensagem) {
    echo json_encode(["success" => $sucesso, "message" => $mensagem]);
    exit;
}

if ($email == "" || $nome == "") {
    responder(false, "Dados em falta");
}

try {
    require "config.php";

    $stmt = $conn->prepare("UPDATE `user` SET nome = ? WHERE email = ?");
    $stmt->bind_param("ss", $nome, $email);
    $stmt->execute();
} catch (Exception $e) {
    responder(false, "Erro na base de dados");
}

responder(true, "Alterações guardadas");