<?php

/** @var yii\web\View $this */
/** @var common\models\Animal[] $animais */

use yii\helpers\Html;
use yii\helpers\Url;
use common\models\Animal;
use common\models\Raca;
use yii\helpers\ArrayHelper;

$this->title = 'Animais para adoção';
$this->registerCssFile('@web/css/homepage.css');
?>

<h1><?= Html::encode($this->title) ?></h1>

<?php if (empty($animais)): ?>
    <p>De momento não há animais para adoção.</p>
<?php endif; ?>
<!-- inicio barra de pesquisa -->
<?= Html::beginForm(['animal/lista-animais'], 'get', [
    'class' => 'home-search',
    'aria-label' => 'Pesquisa',
    'style' => 'margin-top: 10px; margin-bottom: 24px;',
]) ?>

<div class="home-search-title">Encontra e adota</div>

<label class="home-field home-field-lg">Zona
    <?= Html::textInput('zona', Yii::$app->request->get('zona'), ['placeholder' => 'Ex.: Leiria']) ?>
</label>
<label class="home-field">Raça
    <?= Html::textInput('raca', Yii::$app->request->get('raca'), ['placeholder' => 'Todas']) ?>
</label>
<label class="home-field">Idade
    <?= Html::textInput('idade', Yii::$app->request->get('idade'), ['placeholder' => 'Qualquer']) ?>
</label>

<?= Html::submitButton('Procurar', ['class' => 'btn-home btn-home-blue']) ?>
<?= Html::endForm() ?>
<!-- fim barra de pesquisa -->

<!-- inicio cartoes -->
<div class="home-grid" style="grid-template-columns: repeat(auto-fill, 260px);">
    <?php foreach ($animais as $animal): ?>
        <?php
        $foto = empty($animal->fotografias) ? null : $animal->fotografias[0]->caminho;
        $idade = $animal->idade === null ? 'Idade desconhecida' : $animal->idade . ($animal->idade == 1 ? ' ano' : ' anos');
        ?>
        <article class="home-card home-animal">
            <div class="home-animal-photo"
                 style="<?= $foto ? 'background-image:url(' . Html::encode(Url::to('@web/../../backend/web/' . $foto)) . ')' : '' ?>">
                <?= Html::a('♡', ['favorito/toggle', 'id' => $animal->id], [
                    'class' => 'home-fav',
                    'aria-label' => 'Guardar nos favoritos',
                    'data-method' => 'post',
                ]) ?>
            </div>
            <h3><?= Html::encode($animal->nome) ?></h3>
            <div class="home-muted"><?= Html::encode($animal->raca->nome ?? 'Sem raça') ?> • <?= Html::encode($idade) ?></div>
            <div class="home-tags">
                <span class="home-tag home-tag-blue"><?= Html::encode($animal->especie->nome) ?></span>
                <span class="home-tag home-tag-brown"><?= Html::encode($animal->getSexoLabel()) ?></span>
            </div>
            <?= Html::a('Ver', ['animal/view', 'id' => $animal->id], ['class' => 'btn-home btn-home-outline']) ?>
        </article>
    <?php endforeach; ?>
</div>