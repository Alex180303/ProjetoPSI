<?php

namespace backend\modules\api\controllers;

use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;
use yii\filters\AccessControl;

class DescontosController extends ActiveController
{
    public $modelClass = 'common\models\Desconto';


    public function behaviors()
    {
        $behaviors = parent::behaviors();

        unset($behaviors['authenticator']);

        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::class,
            'except' => ['index', 'view', 'descontos'],
        ];

        $behaviors['access'] = [
            'class' => AccessControl::class,
            'except' => ['index', 'view', 'descontos'],
            'rules' => [
                [
                    'allow' => true,
                    'verbs' => ['POST', 'PUT', 'DELETE'],
                    'roles' => ['admin'],
                ],
                [
                    'allow' => true,
                    'verbs' => ['GET'],
                    'roles' => ['@'],
                ],
            ],
        ];

        return $behaviors;
    }


    public function actionDeletedesconto($id){
        $desconto = new $this->modelClass;
        $resc = $desconto::deleteAll(['id' => $id]);
        return $resc;
    }

    public function actionPostDesconto(){
        $desconto = new $this->modelClass;
        $desconto->load(\Yii::$app->request->getBodyParams(), '');

        if ($desconto->save()) {
            return $desconto;
        }

        \Yii::$app->response->setStatusCode(422);
        return $desconto->getErrors();
    }

    public function actionPutdesconto($id){
        $desconto = ($this->modelClass)::findOne($id);
        if ($desconto === null) {
            throw new \yii\web\NotFoundHttpException("Desconto não encontrado.");
        }

        $desconto->load(\Yii::$app->request->getBodyParams(), '');
        if ($desconto->save()) {
            return $desconto;
        }
        return $desconto->getErrors();
    }



}
