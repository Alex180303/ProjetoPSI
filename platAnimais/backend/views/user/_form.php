<?php

use yii\helpers\ArrayHelper;
use yii\helpers\Html;
use yii\widgets\ActiveForm;

/** @var yii\web\View $this */
/** @var backend\models\UserForm $model */

$roles = ArrayHelper::map(
        array_diff_key(Yii::$app->authManager->getRoles(), ['visitante' => 1]),
        'name', 'name'
);
?>
<div class="user-form">

    <?php $form = ActiveForm::begin(); ?>

    <?= $form->field($model, 'username')->textInput(['maxlength' => true]) ?>
    <?= $form->field($model, 'email')->textInput(['maxlength' => true]) ?>
    <?= $form->field($model, 'password')->passwordInput()
            ->hint('Na edição, deixar em branco para manter a password atual.') ?>
    <?= $form->field($model, 'role')->dropDownList($roles, ['prompt' => 'Selecionar...']) ?>
    <?= $form->field($model, 'status')->dropDownList([10 => 'Ativo', 9 => 'Inativo']) ?>

    <div class="form-group">
        <?= Html::submitButton('Guardar', ['class' => 'btn btn-success']) ?>
    </div>

    <?php ActiveForm::end(); ?>

</div>