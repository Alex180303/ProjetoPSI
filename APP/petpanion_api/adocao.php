<?php
// adocao.php
// Recebe um pedido de adoção (email do utilizador + id do animal) e guarda-o na tabela adocao.
// O estado fica "Pendente" até o backend (Yii) o processar.
header("Content-Type: application/json; charset=utf-8");

$email    = $_POST["email"] ?? "";
$animalId = (int) ($_POST["animal_id"] ?? 0);

function responder($sucesso, $mensagem) {
    echo json_encode(["success" => $sucesso, "message" => $mensagem]);
    exit;
}

if ($email == "" || $animalId <= 0) {
    responder(false, "Dados em falta");
}

try {
    require "config.php";

    // 1. Quem é o utilizador? (a app só conhece o email)
    $stmt = $conn->prepare("SELECT id FROM `user` WHERE email = ?");
    $stmt->bind_param("s", $email);
    $stmt->execute();
    $utilizador = $stmt->get_result()->fetch_assoc();
    if (!$utilizador) {
        responder(false, "Utilizador não encontrado");
    }
    $utilizadorId = $utilizador["id"];

// Já existe um pedido deste utilizador para este animal?
    $stmt = $conn->prepare("SELECT id FROM adocao WHERE utilizador_id = ? AND animal_id = ?");
    $stmt->bind_param("ii", $utilizadorId, $animalId);
    $stmt->execute();
    if ($stmt->get_result()->fetch_assoc()) {
        responder(false, "Já fizeste um pedido para este animal");
    }

    // 2. Guarda o pedido
    $estado = "Pendente";
    $stmt = $conn->prepare("INSERT INTO adocao (data_submissao, estado, animal_id, utilizador_id) VALUES (NOW(), ?, ?, ?)");
    $stmt->bind_param("sii", $estado, $animalId, $utilizadorId);
    $stmt->execute();
} catch (Exception $e) {
    responder(false, "Erro na base de dados");
}

responder(true, "Pedido submetido");