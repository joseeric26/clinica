BEGIN;

-- Cria o usuário de conexão da API.
CREATE ROLE clinica_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;

GRANT CONNECT ON DATABASE clinica_teste TO clinica_app;
GRANT USAGE ON SCHEMA public TO clinica_app;

-- A API cadastra pacientes, autentica e gerencia reservas.
GRANT SELECT, INSERT ON public.pacientes TO clinica_app;
GRANT SELECT, INSERT, UPDATE ON public.agendamentos TO clinica_app;

-- O trigger usa a conexão da API para gravar o histórico.
GRANT INSERT ON public.agendamento_comandos TO clinica_app;

GRANT USAGE ON SEQUENCE
    public.pacientes_id_seq,
    public.agendamentos_id_seq,
    public.agendamento_comandos_id_seq
TO clinica_app;

COMMIT;