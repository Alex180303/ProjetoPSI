<?php
namespace console\controllers;

use yii\console\Controller;
use common\Mosquitto\Cliente;

class MqttController extends Controller
{
    public function actionTeste()
    {
        $ok = Cliente::publicar('utilizador/1/notificacoes', [
            'mensagem' => 'Ola',
        ]);
        echo $ok ? "Publicado\n" : "Falhou (ver runtime/logs)\n";
    }
}