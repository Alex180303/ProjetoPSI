<?php
namespace common\Mosquitto;

use PhpMqtt\Client\MqttClient;
//envia por mqtt
class Cliente
{
    private const HOST = '127.0.0.1';
    private const PORT = 1883;

    public static function publicar(string $topico, array $dados): bool
    {
        try {
            $mqtt = new MqttClient(self::HOST, self::PORT, 'platanimais-backend-' . uniqid());
            $mqtt->connect();
            $mqtt->publish($topico, json_encode($dados, JSON_UNESCAPED_UNICODE), 1, false);
            $mqtt->disconnect();
            return true;
        } catch (\Throwable $e) {
            \Yii::error('MQTT: ' . $e->getMessage(), 'mqtt');
            return false;
        }
    }
}