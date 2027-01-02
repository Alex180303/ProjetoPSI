<?php

use common\models\Animal;
use common\models\Especie;
use common\models\Porte;
use common\models\Raca;
use yii\grid\ActionColumn;
use yii\grid\GridView;
use yii\helpers\ArrayHelper;
use yii\helpers\Html;
use yii\helpers\Url;


/** @var yii\web\View $this */
/** @var backend\models\AnimalSearch $searchModel */
/** @var yii\data\ActiveDataProvider $dataProvider */

$this->title = 'Animais';
$this->params['breadcrumbs'][] = $this->title;
?>
<div class="animal-index">

    <h1><?= Html::encode($this->title) ?></h1>

    <p>
        <?= Html::a('Criar animal', ['create'], ['class' => 'btn btn-success']) ?>
    </p>

    <?= GridView::widget([
            'dataProvider' => $dataProvider,
            'filterModel' => $searchModel,
            'columns' => [
                    ['class' => 'yii\grid\SerialColumn'],

                    'id',
                    'nome',
                    [
                            'attribute' => 'especie_id',
                            'label' => 'Espécie',
                            'value' => fn (Animal $m) => $m->especie->nome ?? '—',
                            'filter' => ArrayHelper::map(Especie::find()->all(), 'id', 'nome'),
                    ],
                    [
                            'attribute' => 'raca_id',
                            'label' => 'Raça',
                            'value' => function ($model) {
                                return $model->raca->nome ?? '—';
                            },
                            'filter' => ArrayHelper::map(Raca::find()->asArray()->all(), 'id', 'nome'),
                    ],
                    [
                            'attribute' => 'porte_id',
                            'label' => 'Porte',
                            'value' => fn (Animal $m) => $m->porte->nome ?? '—',
                            'filter' => ArrayHelper::map(Porte::find()->all(), 'id', 'nome'),
                    ],
                    [
                            'attribute' => 'sexo',
                            'value' => fn (Animal $m) => $m->getSexoLabel(),
                            'filter' => Animal::sexos(),
                    ],
                    'idade',
                    'cor',
                    [
                            'class' => ActionColumn::className(),
                            'urlCreator' => function ($action, Animal $model, $key, $index, $column) {
                                return Url::toRoute([$action, 'id' => $model->id]);
                            },
                    ],
            ],
    ]); ?>

</div>