<?php
use yii\helpers\Html;

/* @var $faqs common\models\Faq[] */

$this->title = 'Perguntas Frequentes';
?>

    <h1><?= Html::encode($this->title) ?></h1>

<?php foreach ($faqs as $faq): ?>
    <h3><?= Html::encode($faq->pergunta) ?></h3>
    <p><?= nl2br(Html::encode($faq->resposta)) ?></p>
<?php endforeach; ?>