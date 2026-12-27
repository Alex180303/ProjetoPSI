<?php
// pedidos.php?email=ana@gmail.com
// Devolve os pedidos de adoção desse utilizador (com o nome do animal) em JSON.
header("Content-Type: application/json; charset=utf-8");
require "config.php";

$email = trim($_GET["email"] ?? "");

$stmt = $conn->prepare("SELECT adocao.id, animal.nome AS animal,
                               DATE_FORMAT(adocao.data_submissao, '%d/%m/%Y') AS data_submissao,
                               CASE adocao.estado
                                   WHEN 0 THEN 'Pendente'
                                   WHEN 1 THEN 'Aceitado'
                                   WHEN 2 THEN 'Recusado'
                                   ELSE 'Desconhecido'
                               END AS estado
                        FROM adocao
                        JOIN animal ON adocao.animal_id = animal.id
                        JOIN `user` ON adocao.utilizador_id = `user`.id
                        WHERE `user`.email = ?
                        ORDER BY adocao.id DESC");
$stmt->bind_param("s", $email);
$stmt->execute();
echo json_encode($stmt->get_result()->fetch_all(MYSQLI_ASSOC));