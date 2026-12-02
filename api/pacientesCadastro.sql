-- Acrescenta os campos do cadastro à tabela existente.
ALTER TABLE public.pacientes
    ADD COLUMN nome_social VARCHAR(120),
    ADD COLUMN cpf VARCHAR(11) NOT NULL,
    ADD COLUMN nome_mae VARCHAR(120) NOT NULL,
    ADD COLUMN cep VARCHAR(8) NOT NULL,
    ADD COLUMN pais_nascimento VARCHAR(100) NOT NULL,
    ADD COLUMN sexo VARCHAR(30) NOT NULL;