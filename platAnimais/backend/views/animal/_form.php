<?php
/**
 * Ficheiro de view: platAnimais\backend\views\animal\_form.php
 *
 * View do controller 'animal' (backend CRUD).
 * Formulário parcial reutilizável para criação e edição.
 * Responsabilidade: apresentar dados e interações de UI recorrendo a widgets/helpers do Yii2.
 */

use common\models\Animal;
use common\models\Especie;
use common\models\Porte;
use common\models\Raca;
use common\models\User;
use yii\helpers\ArrayHelper;
use yii\helpers\Html;
use yii\helpers\Json;
use yii\widgets\ActiveForm;
use common\models\Associacao;

/** @var yii\web\View $this */
/** @var common\models\Animal $model */
/** @var yii\widgets\ActiveForm $form */

$racasJs = array_map(
        fn (Raca $r) => ['id' => $r->id, 'nome' => $r->nome, 'especie_id' => $r->especie_id],
        Raca::find()->orderBy('nome')->all()
);
?>

    <div class="animal-form">
<!--        1 5/6 formulario com activeform-->
        <?php $form = ActiveForm::begin(['options' => ['enctype' => 'multipart/form-data']]); ?>

        <?= $form->field($model, 'nome')->textInput(['maxlength' => true]) ?>

        <?= $form->field($model, 'idade')->textInput() ?>

        <?= $form->field($model, 'sexo')->dropDownList(Animal::sexos(), ['prompt' => 'Selecionar...']) ?>

        <?= $form->field($model, 'cor')->textInput(['maxlength' => true]) ?>

        <?= $form->field($model, 'descricao')->textarea(['rows' => 6]) ?>

        <?= $form->field($model, 'porte_id')->dropDownList(
                ArrayHelper::map(Porte::find()->orderBy('nome')->all(), 'id', 'nome'),
                ['prompt' => 'Sem porte']
        ) ?>

        <?= $form->field($model, 'especie_id')->dropDownList(
                ArrayHelper::map(Especie::find()->orderBy('nome')->all(), 'id', 'nome'),
                ['prompt' => 'Selecionar espécie...']
        ) ?>

        <?= $form->field($model, 'raca_id')->dropDownList([], ['prompt' => 'Sem raça']) ?>

        <?= $form->field($model, 'utilizador_id')->dropDownList(
                ArrayHelper::map(User::find()->where(['status' => User::STATUS_ACTIVE])->orderBy('username')->all(), 'id', 'username'),
                ['prompt' => 'Sem dono']
        ) ?>

        <?= $form->field($model, 'associacao_id')->dropDownList(
                ArrayHelper::map(Associacao::find()->orderBy('nome')->all(), 'id', 'nome'),
                ['prompt' => 'Sem associação']
        ) ?>

        <?= $form->field($model, 'ficheiros[]')->fileInput(['multiple' => true, 'accept' => 'image/*']) ?>


        <div class="form-group">
            <?= Html::submitButton('Guardar', ['class' => 'btn btn-success']) ?>
        </div>

        <?php ActiveForm::end(); ?>

    </div>

<?php
$this->registerJs("
    const racas = " . Json::encode($racasJs) . ";
    const racaAtual = " . Json::encode($model->raca_id) . ";
    const selEspecie = document.getElementById('animal-especie_id');
    const selRaca = document.getElementById('animal-raca_id');

    function carregarRacas(manterSelecao) {
        const especie = selEspecie.value;
        selRaca.innerHTML = '';
        selRaca.add(new Option('Sem raça', ''));

        racas
            .filter(r => String(r.especie_id) === especie)
            .forEach(r => {
                const selecionada = manterSelecao && String(r.id) === String(racaAtual);
                selRaca.add(new Option(r.nome, r.id, false, selecionada));
            });

        selRaca.disabled = especie === '';
    }

    selEspecie.addEventListener('change', function () { carregarRacas(false); });
    carregarRacas(true);
");
?>