<?php

namespace backend\modules\api\controllers;

use common\models\Adocao;
use common\models\Animal;
use Yii;
use yii\data\ActiveDataProvider;
use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;
use yii\web\ForbiddenHttpException;
use yii\web\NotFoundHttpException;

class AdocaoController extends ActiveController
{
    public $modelClass = 'common\models\Adocao'; //cria CRUD REST automaticamente

    public function behaviors()
    {
        $behaviors = parent::behaviors();
        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::class, //exige um token
        ];
        return $behaviors;
    }

    public function actions()
    {
        $actions = parent::actions();
        unset($actions['create'], $actions['update'], $actions['delete']);
        $actions['index']['prepareDataProvider'] = [$this, 'prepareDataProvider'];
        return $actions;
    }

    public function prepareDataProvider()
    {
        $query = Adocao::find()->joinWith('animal');

        if (!Yii::$app->user->can('admin')) {
            $id = Yii::$app->user->id;
            $query->andWhere(['or',
                ['adocao.utilizador_id' => $id],
                ['animal.utilizador_id' => $id],
            ]);
        }

        return new ActiveDataProvider(['query' => $query]);
    }


    public function checkAccess($action, $model = null, $params = [])
    {
        if ($action === 'view' && $model !== null && !$this->podeVer($model)) {
            throw new ForbiddenHttpException('Não tens acesso a este pedido.');
        }
    }

    public function actionCreate()
    {
        $userId = (int) Yii::$app->user->id;
        $animal = Animal::findOne(Yii::$app->request->getBodyParam('animal_id'));

        if ($animal === null) {
            throw new NotFoundHttpException('Animal não encontrado.');
        }

        if ((int) $animal->utilizador_id === $userId) {
            throw new ForbiddenHttpException('Não podes candidatar-te ao teu próprio animal.');
        }

        $jaAdotado = Adocao::find()
            ->where(['animal_id' => $animal->id, 'estado' => Adocao::ESTADO_APROVADO])
            ->exists();
        $jaPediu = Adocao::find()
            ->where(['animal_id' => $animal->id, 'utilizador_id' => $userId])
            ->exists();

        if ($jaAdotado || $jaPediu) {
            Yii::$app->response->statusCode = 422;
            return [[
                'field' => 'animal_id',
                'message' => $jaAdotado
                    ? 'Este animal já foi adotado.'
                    : 'Já existe um pedido teu para este animal.',
            ]];
        }

        $adocao = new Adocao();
        $adocao->animal_id = $animal->id;
        $adocao->utilizador_id = $userId;
        $adocao->estado = Adocao::ESTADO_PENDENTE;

        if ($adocao->save()) {
            Yii::$app->response->statusCode = 201;
        }

        return $adocao;
    }

    public function actionDelete($id)
    {
        $adocao = $this->findAdocao($id);

        $ehAdotante = (int) $adocao->utilizador_id === (int) Yii::$app->user->id;

        if (!$ehAdotante && !Yii::$app->user->can('admin')) {
            throw new ForbiddenHttpException('Só podes cancelar os teus pedidos.');
        }
        if ((int) $adocao->estado !== Adocao::ESTADO_PENDENTE && !Yii::$app->user->can('admin')) {
            throw new ForbiddenHttpException('Só é possível cancelar pedidos pendentes.');
        }

        $adocao->delete();
        Yii::$app->response->statusCode = 204;
        return null;
    }

    public function actionAprovado($id)
    {
        return $this->mudarEstado($id, Adocao::ESTADO_APROVADO);
    }

    public function actionPendente($id)
    {
        return $this->mudarEstado($id, Adocao::ESTADO_PENDENTE);
    }

    public function actionRejeitado($id)
    {
        return $this->mudarEstado($id, Adocao::ESTADO_RECUSADO);
    }

    private function mudarEstado($id, int $estado)
    {
        $adocao = $this->findAdocao($id);

        $ehDono = $adocao->animal !== null
            && (int) $adocao->animal->utilizador_id === (int) Yii::$app->user->id;

        if (!$ehDono && !Yii::$app->user->can('admin')) {
            throw new ForbiddenHttpException('Só o dono do animal pode avaliar este pedido.');
        }

        $adocao->estado = $estado;
        $adocao->save(false);

        return $adocao;
    }

    private function podeVer(Adocao $adocao): bool
    {
        $id = (int) Yii::$app->user->id;

        return Yii::$app->user->can('admin')
            || (int) $adocao->utilizador_id === $id
            || ($adocao->animal !== null && (int) $adocao->animal->utilizador_id === $id);
    }

    private function findAdocao($id): Adocao
    {
        $adocao = Adocao::findOne($id);

        if ($adocao === null) {
            throw new NotFoundHttpException('Adoção não encontrada.');
        }

        return $adocao;
    }
}