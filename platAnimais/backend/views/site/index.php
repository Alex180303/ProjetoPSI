<?php

use yii\helpers\Html;
use yii\helpers\Url;

/* @var $this \yii\web\View */
/* @var $totalAnimais int */
/* @var $totalAdocoes int */
/* @var $totalAssociacoes int */
/* @var $totalFichas int */
/* @var $recentes common\models\Adocao[] */

$this->title = 'Dashboard';

$username = Yii::$app->user->isGuest ? 'Visitante' : Yii::$app->user->identity->username;

$stats = [
        [
                'label' => 'Animais',
                'value' => (string) $totalAnimais,
                'icon' => 'fas fa-paw',
                'class' => 'bg-info',
                'url' => ['/animal/index'],
        ],
        [
                'label' => 'Pedidos de adoção',
                'value' => (string) $totalAdocoes,
                'icon' => 'fas fa-heart',
                'class' => 'bg-success',
                'url' => ['/adocao/index'],
        ],
        [
                'label' => 'Associações',
                'value' => (string) $totalAssociacoes,
                'icon' => 'fas fa-building',
                'class' => 'bg-warning',
                'url' => ['/associacao/index'],
        ],
        [
                'label' => 'Fichas de vacinação',
                'value' => (string) $totalFichas,
                'icon' => 'fas fa-syringe',
                'class' => 'bg-danger',
                'url' => ['/ficha-clinica/index'],
        ],
];
?>
<div class="container-fluid">

    <!-- Banner de boas-vindas -->
    <div class="welcome-banner">
        <div>
            <h3 class="mb-1">Olá, <?= Html::encode($username) ?></h3>
            <p class="mb-0">Bem-vindo ao back-office do PlatAnimais. Aqui podes gerir animais, associações e pedidos de adoção.</p>
        </div>
        <i class="fas fa-paw welcome-banner-icon" aria-hidden="true"></i>
    </div>

    <!-- Estatísticas -->
    <div class="row">
        <?php foreach ($stats as $stat): ?>
            <div class="col-lg-3 col-6">
                <div class="small-box <?= $stat['class'] ?>">
                    <div class="inner">
                        <h3><?= Html::encode($stat['value']) ?></h3>
                        <p><?= Html::encode($stat['label']) ?></p>
                    </div>
                    <div class="icon">
                        <i class="<?= $stat['icon'] ?>"></i>
                    </div>
                    <a href="<?= Url::to($stat['url']) ?>" class="small-box-footer">
                        Ver detalhes <i class="fas fa-arrow-circle-right"></i>
                    </a>
                </div>
            </div>
        <?php endforeach; ?>
    </div>

    <div class="row">

        <!-- Pedidos recentes -->
        <div class="col-lg-7">
            <div class="card">
                <div class="card-header">
                    <h3 class="card-title">Pedidos de adoção recentes</h3>
                    <div class="card-tools">
                        <a href="<?= Url::to(['/adocao/index']) ?>" class="btn btn-tool">
                            Ver todos <i class="fas fa-arrow-right"></i>
                        </a>
                    </div>
                </div>
                <div class="card-body p-0">
                    <table class="table table-striped table-valign-middle mb-0">
                        <thead>
                        <tr>
                            <th>Animal</th>
                            <th>Adotante</th>
                            <th>Estado</th>
                            <th class="text-right">Data</th>
                        </tr>
                        </thead>
                        <tbody>
                        <?php if (empty($recentes)): ?>
                            <tr>
                                <td colspan="4" class="text-center text-muted">Ainda não existem pedidos de adoção.</td>
                            </tr>
                        <?php endif; ?>

                        <?php foreach ($recentes as $adocao): ?>
                            <tr>
                                <td><?= Html::encode($adocao->animal->nome ?? '—') ?></td>
                                <td><?= Html::encode($adocao->utilizador->perfil->nome ?? $adocao->utilizador->username ?? '—') ?></td>
                                <td>
                                        <span class="badge badge-<?= $adocao->getEstadoBadge() ?>">
                                            <?= Html::encode($adocao->getEstadoLabel()) ?>
                                        </span>
                                </td>
                                <td class="text-right text-muted">
                                    <?= Yii::$app->formatter->asDate($adocao->data_submissao, 'php:d/m/Y') ?>
                                </td>
                            </tr>
                        <?php endforeach; ?>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Progresso -->
        <div class="col-lg-5">
            <div class="card">
                <div class="card-header">
                    <h3 class="card-title">Estado do sistema</h3>
                </div>
                <div class="card-body">

                    <p class="mb-1">Pedidos analisados</p>
                    <div class="progress progress-sm mb-3">
                        <div class="progress-bar bg-success" style="width: 72%"></div>
                    </div>

                    <p class="mb-1">Fichas de vacinação completas</p>
                    <div class="progress progress-sm mb-3">
                        <div class="progress-bar bg-info" style="width: 58%"></div>
                    </div>

                    <p class="mb-1">Animais com associação atribuída</p>
                    <div class="progress progress-sm mb-3">
                        <div class="progress-bar bg-warning" style="width: 41%"></div>
                    </div>

                    <p class="mb-1">Utilizadores ativos</p>
                    <div class="progress progress-sm mb-0">
                        <div class="progress-bar bg-danger" style="width: 85%"></div>
                    </div>

                </div>
            </div>
        </div>

    </div>

</div>