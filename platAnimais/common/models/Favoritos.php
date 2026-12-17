<?php

namespace common\models;

use Yii;

/**
 * This is the model class for table "Favorito".
 *
 * @property int $id
 * @property int $utilizador_id
 * @property int $animal_id
 */
class Favoritos extends \yii\db\ActiveRecord
{


    /**
     * {@inheritdoc}
     */
    public static function tableName()
    {
        return 'Favorito';
    }

    /**
     * {@inheritdoc}
     */
    public function rules()
    {
        return [
            [['utilizador_id', 'animal_id'], 'required'],
            [['utilizador_id', 'animal_id'], 'integer'],
            [['utilizador_id', 'animal_id'], 'unique', 'targetAttribute' => ['utilizador_id', 'animal_id']],
        ];
    }

    /**
     * {@inheritdoc}
     */
    public function attributeLabels()
    {
        return [
            'id' => 'ID',
            'utilizador_id' => 'Utilizador ID',
            'animal_id' => 'Animal ID',
        ];
    }

}
