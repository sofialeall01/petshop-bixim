package model;

public class ServicoInterno extends Servico{
    private String crmv;

    public ServicoInterno(String crmv) {
        this.crmv = crmv;
    }

    public ServicoInterno() {
        
    }

    public ServicoInterno(int id, String descricao,  double valor, String crmv) {
        super(id,descricao, valor);
        this.crmv = crmv;
    }

    public double valorFinalDoServico(){
        return getValor();
    }

    public String getCrmv() {
        return crmv;
    }

    public void setCrmv(String crmv) {
        this.crmv = crmv;
    }

   
    @Override
    public String toString() {
        return "Servico Interno ID: " + getId() + 
               ", Descrição: " + getDescricao() + 
               ", Valor Base: R$ " + getValor() + 
               ", Valor Final: R$ " + valorFinalDoServico() + 
               ", CRMV: " + crmv;
    }

    

    
    
}
