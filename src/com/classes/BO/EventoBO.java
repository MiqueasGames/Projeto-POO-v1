package com.classes.BO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.classes.DAO.EventoDAO;
import com.classes.DTO.Banda;
import com.classes.DTO.Estabelecimento;
import com.classes.DTO.Evento;
import com.classes.DTO.StatusEvento;
import com.classes.Excecao.NegocioException;
import com.classes.Util.Datas;
import com.classes.Util.Validacao;

public class EventoBO {

    private static final int TAMANHO_MAXIMO_DETALHES = 500;

    private final EventoDAO eventoDAO = new EventoDAO();
    private final BandaBO bandaBO = new BandaBO();

    /**
     * Fluxo principal do sistema: o estabelecimento logado marca um evento com uma banda.
     * 1) carrega a banda com a agenda atual; 2) aplica a regra de domínio
     * Estabelecimento.agendarEvento (data futura + banda disponível);
     * 3) confere novamente no banco (reduz o risco de dois agendamentos simultâneos); 4) grava.
     */
    public Evento agendar(Estabelecimento est, Banda banda, LocalDate data, LocalTime horario, String detalhes)
            throws NegocioException {
        if (est == null || est.getCodigo() == 0) {
            throw new NegocioException("Faça login para agendar eventos.");
        }
        String detalhesLimpos = Validacao.opcional(detalhes, "Detalhes", TAMANHO_MAXIMO_DETALHES);

        Banda completa = bandaBO.procurarPorCodigo(banda);
        if (completa == null) {
            throw new NegocioException("Banda não encontrada.");
        }

        Validacao.quando(data, horario);

        Evento evento = est.agendarEvento(completa, data, horario, detalhesLimpos);

        if (eventoDAO.existe(evento)) {
            throw new NegocioException("A banda acabou de ser agendada para esta data por outro estabelecimento.");
        }
        if (!eventoDAO.inserir(evento)) {
            throw new NegocioException("Não foi possível gravar o evento.");
        }
        return evento;
    }

    /** A própria banda registra um show fechado por fora, informando o local. */
    public Evento cadastrarShowDaBanda(Banda banda, LocalDate data, LocalTime horario, String local,
            String detalhes) throws NegocioException {
        if (banda == null || banda.getCodigo() == 0) {
            throw new NegocioException("Faça login como banda para cadastrar shows.");
        }
        Validacao.quando(data, horario);
        Estabelecimento lugar = new Estabelecimento();
        lugar.setNome(Validacao.nome(local, "Local do show", 150));
        lugar.setCidade("show da banda");
        Evento evento = new Evento(data, horario,
                Validacao.opcional(detalhes, "Detalhes", TAMANHO_MAXIMO_DETALHES), banda, lugar);
        if (eventoDAO.existe(evento)) {
            throw new NegocioException("A banda já tem show em " + Datas.formatar(data) + ".");
        }
        if (!eventoDAO.inserir(evento)) {
            throw new NegocioException("Não foi possível gravar o show.");
        }
        return evento;
    }

    // ---------- manutenção: quem contratou OU a banda do evento ----------

    public boolean cancelar(Evento evento, Estabelecimento solicitante, String motivo) throws NegocioException {
        return cancelar(doContratante(evento, solicitante), "contratante", motivo);
    }

    public boolean cancelar(Evento evento, Banda solicitante, String motivo) throws NegocioException {
        return cancelar(daBanda(evento, solicitante), "banda", motivo);
    }

    public boolean alterar(Evento evento, Estabelecimento solicitante, LocalDate data, LocalTime horario,
            String detalhes) throws NegocioException {
        return alterar(doContratante(evento, solicitante), data, horario, detalhes);
    }

    public boolean alterar(Evento evento, Banda solicitante, LocalDate data, LocalTime horario,
            String detalhes) throws NegocioException {
        return alterar(daBanda(evento, solicitante), data, horario, detalhes);
    }

    /** Cancelar libera a data da banda e registra quem cancelou e por quê. */
    private boolean cancelar(Evento atual, String quem, String motivo) throws NegocioException {
        exigirEmAberto(atual);
        String texto = "Cancelado pelo(a) " + quem + ": " + Validacao.nome(motivo, "Motivo", 200);
        if (atual.getDetalhes() != null) {
            texto += " | " + atual.getDetalhes();
        }
        atual.setDetalhes(texto.substring(0, Math.min(texto.length(), TAMANHO_MAXIMO_DETALHES)));
        atual.cancelar();
        return eventoDAO.atualizarStatus(atual);
    }

    private boolean alterar(Evento atual, LocalDate data, LocalTime horario, String detalhes)
            throws NegocioException {
        exigirEmAberto(atual);
        Validacao.quando(data, horario);
        atual.setData(data);
        atual.setHorario(horario);
        atual.setDetalhes(Validacao.opcional(detalhes, "Detalhes", TAMANHO_MAXIMO_DETALHES));
        if (eventoDAO.existe(atual)) { // ignora o próprio evento
            throw new NegocioException("A banda já tem outro show em " + Datas.formatar(data) + ".");
        }
        return eventoDAO.alterar(atual);
    }

    private void exigirEmAberto(Evento evento) throws NegocioException {
        if (evento.getStatus() == StatusEvento.CANCELADO) {
            throw new NegocioException("O evento já está cancelado.");
        }
        if (evento.getData().isBefore(LocalDate.now())) {
            throw new NegocioException("Esse show já aconteceu e não pode mais ser alterado.");
        }
    }

    public Evento procurarPorCodigo(Evento evento) {
        return eventoDAO.procurarPorCodigo(evento);
    }

    public List<Evento> pesquisarTodos() throws NegocioException {
        return Validacao.consultaOk(eventoDAO.pesquisarTodos());
    }

    public List<Evento> pesquisarPorBanda(Banda banda) throws NegocioException {
        return Validacao.consultaOk(eventoDAO.pesquisarPorBanda(banda.getCodigo()));
    }

    public List<Evento> pesquisarPorEstabelecimento(Estabelecimento est) throws NegocioException {
        return Validacao.consultaOk(eventoDAO.pesquisarPorEstabelecimento(est.getCodigo()));
    }

    /** Agenda geral da região: eventos AGENDADOS de hoje em diante. */
    public List<Evento> pesquisarProximos() throws NegocioException {
        return Validacao.consultaOk(eventoDAO.pesquisarProximos(LocalDate.now()));
    }

    private Evento doContratante(Evento evento, Estabelecimento solicitante) throws NegocioException {
        Evento atual = carregar(evento);
        if (solicitante == null || atual.getEstabelecimento().getCodigo() != solicitante.getCodigo()) {
            throw new NegocioException("Você só pode alterar eventos que você contratou.");
        }
        return atual;
    }

    private Evento daBanda(Evento evento, Banda solicitante) throws NegocioException {
        Evento atual = carregar(evento);
        if (solicitante == null || atual.getBanda().getCodigo() != solicitante.getCodigo()) {
            throw new NegocioException("Você só pode alterar shows da sua própria banda.");
        }
        return atual;
    }

    private Evento carregar(Evento evento) throws NegocioException {
        Evento atual = eventoDAO.procurarPorCodigo(evento);
        if (atual == null) {
            throw new NegocioException("Evento não encontrado.");
        }
        return atual;
    }
}
