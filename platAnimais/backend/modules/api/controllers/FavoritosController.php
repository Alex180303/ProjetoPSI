<?php

namespace backend\modules\api\controllers;

use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;

class FavoritosController extends ActiveController
{
    public $modelClass = 'common\models\favoritos';

    public function behaviors()
    {
        $behaviors = parent::behaviors();
        unset($behaviors['authenticator']);
        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::class,
        ];
        return $behaviors;
    }

    public function actions()
    {
        return [];   // cada um só mexe nos seus favoritos
    }

    public function actionGetfavoritos(){
        // o admin vê os favoritos de toda a gente
        if (\Yii::$app->user->can('admin')) {
            return ($this->modelClass)::find()->all();
        }

        // os outros só veem os seus
        return ($this->modelClass)::findAll(['utilizador_id' => \Yii::$app->user->id]);
    }

    public function actionPostfavorito($id){
        $favorito = new $this->modelClass;
        $favorito->utilizador_id = \Yii::$app->user->id;
        $favorito->animal_id = $id;
        $favorito->save();

        return $favorito;
    }

    public function actionDeletefavorito($id){
        return ($this->modelClass)::deleteAll([
            'animal_id' => $id,
            'utilizador_id' => \Yii::$app->user->id,
        ]);
    }
}