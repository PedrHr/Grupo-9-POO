-- Execute uma vez em um banco existente, após backup. Não recria tabelas nem apaga dados.
USE systemBank;
-- Confira se não existem tipos nulos ou vazios antes de prosseguir.
SELECT numeroConta, tipo FROM Conta WHERE tipo IS NULL OR tipo = '';
-- Se a consulta acima retornar registros, corrija-os antes de executar o ALTER.
ALTER TABLE Conta MODIFY tipo VARCHAR(40) CHARACTER SET ascii COLLATE ascii_bin NOT NULL;
