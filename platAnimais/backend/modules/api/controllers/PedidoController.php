<?php
namespace backend\modules\api\controllers;

use Yii;
use yii\db\Query;
use yii\db\Expression;
use yii\filters\auth\HttpBearerAuth;
use yii\rest\Controller;

class PedidoController extends Controller
{
    public function behaviors()
    {
        $behaviors = parent::behaviors();
        $behaviors['authenticator'] = ['class' => HttpBearerAuth::class]; // exige token
        return $behaviors;
    }

    public function actionIndex()
    {
        return (new Query())
            ->select([
                'adocao.id',
                'animal' => 'animal.nome',
                'data_submissao' => new Expression("DATE_FORMAT(adocao.data_submissao, '%d/%m/%Y')"),
                'estado' => new Expression("CASE adocao.estado WHEN 1 THEN 'Pendente' WHEN 2 THEN 'Aprovado' WHEN 0 THEN 'Recusado' ELSE 'Desconhecido' END"),
            ])
            ->from('adocao')
            ->innerJoin('animal', 'adocao.animal_id = animal.id')
            ->where(['adocao.utilizador_id' => Yii::$app->user->id]) // só os do próprio
            ->orderBy(['adocao.id' => SORT_DESC])
            ->all();
    }
}