<?php

namespace backend\modules\api\controllers;

use yii\rest\ActiveController;
use yii\web\NotFoundHttpException;

class NotificacoesController extends ActiveController
{
    public $modelClass = 'common\models\Notificacao';

    public function behaviors()
    {
        $behaviors = parent::behaviors();
        $behaviors['authenticator'] = ['class' => \yii\filters\auth\HttpBearerAuth::class];
        return $behaviors;
    }

    public function actions()
    {
        $actions = parent::actions();
        unset($actions['view'], $actions['create'], $actions['update'], $actions['delete']);
        $actions['index']['prepareDataProvider'] = function () {
            return new \yii\data\ActiveDataProvider([
                'query' => \common\models\Notificacao::find()
                    ->where(['utilizador_id' => \Yii::$app->user->id]),
            ]);
        };
        return $actions;
    }
}
