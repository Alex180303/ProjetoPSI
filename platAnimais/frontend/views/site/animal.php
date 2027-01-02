<?php

use yii\helpers\Html;
use yii\helpers\Url;

/** @var yii\web\View $this */
/** @var common\models\Animal $animal */
/** @var common\models\FichaClinica|null $ficha */
// INÍCIO: título e dados preparados para apresentar

$this->title = $animal->nome;

$fotos = $animal->fotografias ?? [];
$idade = $animal->idade === null
    ? 'Não indicada'
    : $animal->idade . ($animal->idade == 1 ? ' ano' : ' anos');

$sexo = is_numeric($animal->sexo)
    ? $animal->getSexoLabel()
    : $animal->sexo;

$vacinacao = strtolower(trim((string) ($ficha->vacinacao ?? '')));
$vacinado = !in_array($vacinacao, ['', '0', 'nao', 'não'], true);

$esterilizacao = strtolower(trim((string) ($ficha->esterilizacao ?? '')));
$esterilizado = in_array($esterilizacao, ['1', 'sim', 'yes'], true);

$semDoencasRegistadas = trim((string) ($ficha->historico_medico ?? '')) === '';

$fotoUrl = static function ($foto) {
    return Url::to('@web/../../backend/web/' . ltrim($foto->caminho, '/'));
};
// FIM: título e dados preparados para apresentar

?>

    <!-- INÍCIO: conteúdo principal da página do animal -->
    <div class="animal-detail">

        <!-- INÍCIO: ligação para voltar à lista de animais -->
        <p class="animal-back">
            <?= Html::a('← Voltar aos resultados', ['animal/lista-animais']) ?>
        </p>
        <!-- FIM: ligação para voltar à lista de animais -->

        <!-- INÍCIO: nome do animal -->
        <h1><?= Html::encode($animal->nome) ?></h1>
        <!-- FIM: nome do animal -->

        <!-- INÍCIO: grelha com fotografias e informação -->
        <div class="animal-detail-grid">

            <!-- INÍCIO: galeria de fotografias -->
            <section class="animal-gallery" aria-label="Fotografias do animal">

                <!-- INÍCIO: fotografia principal -->
                <div class="animal-photo-main">
                    <?php if (!empty($fotos)): ?>
                        <?= Html::img($fotoUrl($fotos[0]), [
                            'id' => 'animal-main-photo',
                            'alt' => 'Fotografia de ' . $animal->nome,
                        ]) ?>
                    <?php else: ?>
                        <div class="animal-photo-placeholder">
                            Fotografia não disponível
                        </div>
                    <?php endif; ?>
                </div>
                <!-- FIM: fotografia principal -->

                <!-- INÍCIO: miniaturas para trocar a fotografia principal -->
                <?php if (count($fotos) > 1): ?>
                    <div class="animal-thumbnails">
                        <?php foreach ($fotos as $index => $foto): ?>
                            <?= Html::button(
                                Html::img($fotoUrl($foto), [
                                    'alt' => 'Fotografia ' . ($index + 1)
                                        . ' de ' . $animal->nome,
                                ]),
                                [
                                    'type' => 'button',
                                    'class' => 'animal-thumbnail'
                                        . ($index === 0 ? ' active' : ''),
                                    'data-photo' => $fotoUrl($foto),
                                    'aria-label' => 'Ver fotografia '
                                        . ($index + 1),
                                ]
                            ) ?>
                        <?php endforeach; ?>
                    </div>
                <?php endif; ?>
                <!-- FIM: miniaturas -->

            </section>
            <!-- FIM: galeria de fotografias -->

            <!-- INÍCIO: coluna com os dados do animal -->
            <section class="animal-information">

                <!-- INÍCIO: idade, género, tamanho, cor e zona -->
                <div class="animal-facts">
                    <p><strong>Idade:</strong> <?= Html::encode($idade) ?></p>
                    <p><strong>Género:</strong> <?= Html::encode($sexo) ?></p>
                    <p>
                        <strong>Tamanho:</strong>
                        <?= Html::encode($animal->porte->nome ?? 'Não indicado') ?>
                    </p>
                    <p>
                        <strong>Cor:</strong>
                        <?= Html::encode($animal->cor ?: 'Não indicada') ?>
                    </p>
                    <p>
                        <strong>Zona:</strong>
                        <?= Html::encode($animal->localidade ?: 'Não indicada') ?>
                    </p>
                </div>
                <!-- FIM: dados do animal -->

                <!-- INÍCIO: estado de saúde -->
                <div class="animal-health">
                    <h2>Saúde</h2>

                    <ul>
                        <li class="<?= $esterilizado ? 'is-yes' : 'is-unknown' ?>">
                            <?= $esterilizado ? '✓' : '○' ?> Esterilizado
                        </li>
                        <li class="<?= $vacinado ? 'is-yes' : 'is-unknown' ?>">
                            <?= $vacinado ? '✓' : '○' ?> Vacinado
                        </li>
                        <li class="<?= $semDoencasRegistadas ? 'is-yes' : 'is-unknown' ?>">
                            <?= $semDoencasRegistadas ? '✓' : '○' ?>
                            Sem doenças registadas
                        </li>
                    </ul>
                </div>
                <!-- FIM: estado de saúde -->

                <!-- INÍCIO: descrição do animal -->
                <div class="animal-about">
                    <h2>Sobre</h2>
                    <p>
                        <?= nl2br(Html::encode(
                            $animal->descricao ?: 'Ainda não foi adicionada uma descrição.'
                        )) ?>
                    </p>
                </div>
                <!-- FIM: descrição do animal -->

                <!-- INÍCIO: botões de contacto -->
                <div class="animal-actions">
                    <?= Html::a('Pedir adoção', [
                        'site/contact',
                        'assunto' => 'Pedido de adoção de ' . $animal->nome,
                    ], ['class' => 'animal-button animal-button-primary']) ?>

                    <?= Html::a('Contactar', [
                        'site/contact',
                        'assunto' => 'Informações sobre ' . $animal->nome,
                    ], ['class' => 'animal-button animal-button-outline']) ?>
                </div>
                <!-- FIM: botões de contacto -->

            </section>
            <!-- FIM: coluna com os dados do animal -->

        </div>
        <!-- FIM: grelha com fotografias e informação -->

    </div>
    <!-- FIM: conteúdo principal da página do animal -->

<?php
// INÍCIO: JavaScript das miniaturas
$this->registerJs(<<<'JS'
document.querySelectorAll('.animal-thumbnail').forEach((button) => {
    button.addEventListener('click', () => {
        const mainPhoto = document.getElementById('animal-main-photo');
        if (!mainPhoto) return;

        mainPhoto.src = button.dataset.photo;

        document.querySelectorAll('.animal-thumbnail').forEach((item) => {
            item.classList.remove('active');
        });

        button.classList.add('active');
    });
});
JS);
// FIM: JavaScript das miniaturas
?>