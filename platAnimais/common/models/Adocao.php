<?php

namespace common\models;

use Yii;
use common\Mosquitto\Cliente;

/**
 * Esta e a classe de modelo para a tabela "adocao".
 *
 * @property int $id
 * @property string $data_submissao
 * @property int $estado
 * @property int $animal_id
 * @property int $utilizador_id
 *
 * @property Animal $animal
 * @property User $utilizador
 */
class Adocao extends \yii\db\ActiveRecord
{ //se aprovado, Define ESTADO_APROVADO = 2. Quando gravas, o Yii chama sozinho o afterSave(), que cria a notificação.
    const ESTADO_PENDENTE   = 1;
    const ESTADO_APROVADO   = 2;
    const ESTADO_RECUSADO   = 0;

    public static function estados(): array
    {
        return [
            self::ESTADO_PENDENTE   => ['Pendente', 'Pendente'],
            self::ESTADO_APROVADO   => ['Aprovado', 'Aprovado'],
            self::ESTADO_RECUSADO   => ['Recusado', 'Recusado'],
        ];
    }

    public function getEstadoLabel(): string
    {
        return self::estados()[$this->estado][1] ?? (string) $this->estado;
    }

    public function getEstadoBadge(): string
    {
        return self::estados()[$this->estado][0] ?? 'secondary';
    }


    /**
     * {@inheritdoc}
     */
    public static function tableName()
    {
        return 'adocao';
    }

    /**
     * {@inheritdoc}
     */
    public function rules()
    {
        return [
            [['estado'], 'default', 'value' => self::ESTADO_PENDENTE],
            [['data_submissao'], 'safe'],
            [['estado', 'animal_id', 'utilizador_id'], 'integer'],
            [['animal_id', 'utilizador_id'], 'required'],
            [['animal_id'], 'exist', 'skipOnError' => true, 'targetClass' => Animal::class, 'targetAttribute' => ['animal_id' => 'id']],
            [['utilizador_id'], 'exist', 'skipOnError' => true, 'targetClass' => User::class, 'targetAttribute' => ['utilizador_id' => 'id']],
        ];
    }

    /**
     * {@inheritdoc}
     */
    public function attributeLabels()
    {
        return [
            'id' => 'ID',
            'data_submissao' => 'Data Submissao',
            'estado' => 'Estado',
            'animal_id' => 'Animal ID',
            'utilizador_id' => 'Utilizador ID',
        ];
    }

    /**
     * Obtem a query para [[Animal]].
     *
     * @return \yii\db\ActiveQuery
     */
    public function getAnimal()
    {
        return $this->hasOne(Animal::class, ['id' => 'animal_id']);
    }

    /**
     * Obtem a query para [[Utilizador]].
     *
     * @return \yii\db\ActiveQuery
     */
    public function getUtilizador()
    {
        return $this->hasOne(User::class, ['id' => 'utilizador_id']);
    }



    public function afterSave($insert, $changedAttributes)
    {
        parent::afterSave($insert, $changedAttributes);

        $animal = $this->animal;
        if (!$animal) {
            return;
        }

        if ($insert) {
            $this->notificar(
                $animal->utilizador_id,
                'Recebeste uma nova candidatura para ' . $animal->nome
            );
        } elseif (array_key_exists('estado', $changedAttributes)) {
            $this->notificar(
                $this->utilizador_id,
                'A tua candidatura a ' . $animal->nome . ' passou a: ' . $this->getEstadoLabel()
            );
        }
    }

    private function notificar($idDestinatario, $mensagem)
    {
        if (empty($idDestinatario)) {
            return;
        }

        $n = new Notificacao();
        $n->utilizador_id = $idDestinatario;
        $n->mensagem = $mensagem;
        $n->save(false);

        Cliente::publicar(
            "utilizador/{$idDestinatario}/notificacoes",
            [
                'id' => $n->id,
                'mensagem' => $mensagem,
                'adocao_id' => $this->id,
            ]
        );
    }
}
