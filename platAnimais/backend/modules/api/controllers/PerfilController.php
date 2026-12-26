<?php

namespace backend\modules\api\controllers;

use yii\data\ActiveDataProvider;
use yii\filters\auth\HttpBasicAuth;
use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;
use yii\web\ForbiddenHttpException;
use yii\web\NotFoundHttpException;

class PerfilController extends ActiveController
{
    public $modelClass = 'common\models\Perfil';
    public $user = null;

    public function behaviors()
    {
        $behaviors = parent::behaviors();
        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::className(),
            'auth' => [$this, 'auth'],
        ];
        return $behaviors;
    }

    public function auth($username, $password)
    {
        $user = \common\models\User::findByUsername($username);
        if ($user && $user->validatePassword($password)) {
            $this->user = $user;   // guardar user autenticado
            return $user;
        }
        throw new ForbiddenHttpException('No authentication'); // 403
    }

    public function actions()
    {
        $actions = parent::actions();

        $actions['index']['prepareDataProvider'] = function () {
            $query = ($this->modelClass)::find();
            if (!\Yii::$app->user->can('gerirUtilizadores')) {
                $query->andWhere(['utilizador_id' => $this->user->id]);
            }
            return new ActiveDataProvider(['query' => $query]);
        };

        return $actions;
    }

    // Corre em view, update e delete
    public function checkAccess($action, $model = null, $params = [])
    {
        if ($model !== null && $this->user) {
            if ($model->utilizador_id != $this->user->id
                && !\Yii::$app->user->can('gerirUtilizadores')) {
                throw new ForbiddenHttpException('Proibido');
            }
        }
    }

    public function actionPorUser($user_id)
    {
        $perfil = ($this->modelClass)::findOne(['utilizador_id' => $user_id]);

        if ($perfil === null) {
            throw new NotFoundHttpException('Perfil não encontrado.');
        }

        $this->checkAccess('por-user', $perfil);
        return $perfil;
    }


    public function actionPostperfil()
    {
        $perfil = new $this->modelClass;
        $perfil->load(\Yii::$app->request->getBodyParams(), '');

        if ($perfil->save()) {
            return $perfil;
        }

        return $perfil->getErrors();
    }




    public function actionPutperfil($perfil)
    {
        $model = ($this->modelClass)::findOne($perfil);

        if ($model === null) {
            throw new \yii\web\NotFoundHttpException('Perfil não encontrado.');
        }

        $this->checkAccess('update', $model);   // só o próprio (ou admin)

        $model->load(\Yii::$app->request->getBodyParams(), '');

        if ($model->save()) {
            return $model;
        }

        \Yii::$app->response->setStatusCode(422);
        return $model->getErrors();
    }



    public function actionDeleteperfil($perfil)
    {
        $model = ($this->modelClass)::findOne($perfil);

        if ($model === null) {
            throw new \yii\web\NotFoundHttpException('Perfil não encontrado.');
        }

        $this->checkAccess('delete', $model);

        $model->delete();
        return ['deleted' => 1];
    }

}