<?php
/**
 * Ficheiro de view: platAnimais\backend\views\adocao\index.php
 *
 * View do controller 'adocao' (backend CRUD).
 * Listagem de registos: inclui pesquisa/filtros e grelha com acoes de gestao.
 * Responsabilidade: apresentar dados e interacoes de UI recorrendo a widgets/helpers do Yii2.
 */

use common\models\Adocao;
use yii\helpers\Html;
use yii\helpers\Url;
use yii\grid\ActionColumn;
use yii\grid\GridView;

/** @var yii\web\View $this */
/** @var backend\models\AdocaoSearch $searchModel */
/** @var yii\data\ActiveDataProvider $dataProvider */

$this->title = 'Pedidos de adoção';
$this->params['breadcrumbs'][] = $this->title;
?>
<div class="adocao-index">

    <h1><?= Html::encode($this->title) ?></h1>

    <p>
        <?= Html::a('Criar pedido', ['create'], ['class' => 'btn btn-success']) ?>
    </p>

    <?= GridView::widget([
            'dataProvider' => $dataProvider,
            'filterModel' => $searchModel,
            'columns' => [
                    ['class' => 'yii\grid\SerialColumn'],

                    'id',
                    [
                            'attribute' => 'data_submissao',
                            'format' => ['date', 'php:d/m/Y H:i'],
                    ],
                    [
                            'attribute' => 'animal_id',
                            'label' => 'Animal',
                            'value' => function (Adocao $model) {
                                return $model->animal->nome ?? '—';
                            },
                    ],
                    [
                            'attribute' => 'utilizador_id',
                            'label' => 'Adotante',
                            'value' => function (Adocao $model) {
                                return $model->utilizador->username ?? '—';
                            },
                    ],
                    [
                            'attribute' => 'estado',
                            'format' => 'raw',
                            'value' => function (Adocao $model) {
                                return Html::tag('span', $model->getEstadoLabel(), [
                                        'class' => 'badge badge-' . $model->getEstadoBadge(),
                                ]);
                            },
                            'filter' => [
                                    Adocao::ESTADO_PENDENTE => 'Pendente',
                                    Adocao::ESTADO_APROVADO => 'Aprovado',
                                    Adocao::ESTADO_RECUSADO => 'Recusado',
                            ],
                    ],
                    [
                            'label' => 'Avaliar',
                            'format' => 'raw',
                            'value' => function (Adocao $model) {
                                if ((int) $model->estado !== Adocao::ESTADO_PENDENTE) {
                                    return '';
                                }

                                return Html::a('Aprovar', ['aprovar', 'id' => $model->id], [ //botao 'aprovar' aponta para actionAprovar no backend/controllers/AdocaoController
                                                'class' => 'btn btn-sm btn-success',
                                                'data-method' => 'post',
                                        ]) . ' ' .
                                        Html::a('Recusar', ['recusar', 'id' => $model->id], [
                                                'class' => 'btn btn-sm btn-danger',
                                                'data-method' => 'post',
                                                'data-confirm' => 'Recusar este pedido?',
                                        ]);
                            },
                    ],
                    [
                            'class' => ActionColumn::className(),
                            'urlCreator' => function ($action, Adocao $model, $key, $index, $column) {
                                return Url::toRoute([$action, 'id' => $model->id]);
                            },
                    ],
            ],
    ]); ?>

</div>