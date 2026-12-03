package com.classes.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

import com.classes.Util.Datas;

/** DTO - Apresentação de uma banda em um estabelecimento, em data e hora definidas. */
public class Evento {

    private int codigo;
    private LocalDate data;
    private LocalTime horario;
    private String detalhes;
    private Banda banda;
    private Estabelecimento estabelecimento;
    private StatusEvento status = StatusEvento.AGENDADO;

    public Evento() {
    }

    public Evento(int codigo) {
        setCodigo(codigo);
    }

    public Evento(LocalDate data, LocalTime horario, String detalhes, Banda banda, Estabelecimento estabelecimento) {
        setData(data);
        setHorario(horario);
        setDetalhes(detalhes);
        setBanda(banda);
        setEstabelecimento(estabelecimento);
    }

    // ---------- comportamento previsto no diagrama de classes ----------

    public String exibirDetalhes() {
        StringBuilder sb = new StringBuilder();
        sb.append("Evento");
        if (codigo > 0) {
            sb.append(" #").append(codigo);
        }
        sb.append(" [").append(status.getDescricao()).append("]\n");
        sb.append("  Banda   : ").append(banda != null ? banda.getNome() : "-").append('\n');
        if (estabelecimento != null) {
            sb.append("  Local   : ").append(estabelecimento.getNome())
              .append(" - ").append(estabelecimento.getCidade());
            if (estabelecimento.getEndereco() != null) {
                sb.append(" (").append(estabelecimento.getEndereco()).append(')');
            }
            sb.append('\n');
        }
        sb.append("  Data    : ").append(Datas.formatar(data));
        if (data != null) {
            sb.append(" (").append(Datas.diaDaSemana(data)).append(')');
        }
        sb.append('\n');
        sb.append("  Horário : ").append(Datas.formatar(horario)).append('\n');
        sb.append("  Detalhes: ").append(detalhes == null || detalhes.isBlank() ? "-" : detalhes);
        return sb.toString();
    }

    /** Cancelar libera a data na agenda da banda. */
    public void cancelar() {
        this.status = StatusEvento.CANCELADO;
    }

    // ---------- getters / setters ----------

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }

    public Banda getBanda() {
        return banda;
    }

    public void setBanda(Banda banda) {
        this.banda = banda;
    }

    public Estabelecimento getEstabelecimento() {
        return estabelecimento;
    }

    public void setEstabelecimento(Estabelecimento estabelecimento) {
        this.estabelecimento = estabelecimento;
    }

    public StatusEvento getStatus() {
        return status;
    }

    public void setStatus(StatusEvento status) {
        this.status = status == null ? StatusEvento.AGENDADO : status;
    }

    @Override
    public String toString() {
        return "Evento [codigo=" + codigo + ", data=" + Datas.formatar(data) + ", banda="
                + (banda != null ? banda.getNome() : "-") + ", status=" + status + "]";
    }
}
