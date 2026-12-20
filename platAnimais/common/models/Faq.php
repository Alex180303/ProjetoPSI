<?php

namespace common\models;

/**
 * This is the model class for table "faq".
 *
 * @property int $id
 * @property string $pergunta
 * @property string $resposta
 * @property int $ordem
 * @property int $estado
 */
class Faq extends \yii\db\ActiveRecord
{


    /**
     * {@inheritdoc}
     */
    public static function tableName()
    {
        return 'faq';
    }

    /**
     * {@inheritdoc}
     */
    public function rules()
    {
        return [
            [['ordem'], 'default', 'value' => 0],
            [['estado'], 'default', 'value' => 1],
            [['pergunta', 'resposta'], 'required'],
            [['resposta'], 'string'],
            [['ordem', 'estado'], 'integer'],
            [['pergunta'], 'string', 'max' => 255],
        ];
    }

    /**
     * {@inheritdoc}
     */
    public function attributeLabels()
    {
        return [
            'id' => 'ID',
            'pergunta' => 'Pergunta',
            'resposta' => 'Resposta',
            'ordem' => 'Ordem',
            'estado' => 'Estado',
        ];
    }

}
