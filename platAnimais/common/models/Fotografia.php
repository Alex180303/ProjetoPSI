<?php

namespace common\models;

/**
 * Tabela "fotografia".
 *
 * @property int $id
 * @property int $animal_id
 * @property string $caminho
 *
 * @property Animal $animal
 */
class Fotografia extends \yii\db\ActiveRecord
{
    public static function tableName()
    {
        return 'fotografia';
    }

    public function rules() // 1 2/6 regras de validação do Detail
    {
        return [
            [['animal_id', 'caminho'], 'required'],
            [['animal_id'], 'integer'],
            [['caminho'], 'string', 'max' => 255],
            [['animal_id'], 'exist', 'skipOnError' => true, 'targetClass' => Animal::class, 'targetAttribute' => ['animal_id' => 'id']],
        ];
    }

    public function attributeLabels()
    {
        return [
            'id' => 'ID',
            'animal_id' => 'Animal',
            'caminho' => 'Caminho',
        ];
    }

    public function getAnimal()
    {
        return $this->hasOne(Animal::class, ['id' => 'animal_id']);
    }
}