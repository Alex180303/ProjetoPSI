<?php

use yii\db\Migration;

/**
 * Handles the creation of table `{{%fotografia}}`.
 */
class m261220_185803_create_fotografia_table extends Migration
{
    public function safeUp()
    {
        $tableOptions = null;
        if ($this->db->driverName === 'mysql') {
            $tableOptions = 'CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci ENGINE=InnoDB';
        }

        $this->createTable('{{%fotografia}}', [
            'id' => $this->primaryKey(),
            'animal_id' => $this->integer()->notNull(),
            'caminho' => $this->string(255)->notNull(),
        ], $tableOptions);

        $this->createIndex('idx-fotografia-animal', '{{%fotografia}}', 'animal_id');
        $this->addForeignKey('fk-fotografia-animal', '{{%fotografia}}', 'animal_id', '{{%animal}}', 'id', 'CASCADE');
    }

    public function safeDown()
    {
        $this->dropTable('{{%fotografia}}');
    }
}
