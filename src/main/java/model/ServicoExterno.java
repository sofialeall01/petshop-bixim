package model;

public class ServicoExterno extends Servico {
    private double valorterceirizado;

    public ServicoExterno(double valorterceirizado) {
        this.valorterceirizado = valorterceirizado;
    }

    public ServicoExterno() {
       
    }


    public ServicoExterno(int id, String descricao, double valor, double valorterceirizado) {
        super( id,descricao, valor);
        this.valorterceirizado = valorterceirizado;
    }

    public double getValorterceirizado() {
        return valorterceirizado;
    }

    public void setValorterceirizado(double valorterceirizado) {
        this.valorterceirizado = valorterceirizado;
    }

    public double valorFinalDoServico(){
        return getValor() + valorterceirizado;
    }

   @Override
    public String toString() {
        return "Servico Externo ID: " + getId() + 
               ", Descrição: " + getDescricao() + 
               ", Valor Base: R$ " + getValor() + 
               ", Valor Terceirizado: R$ " + valorterceirizado + 
               ", Valor Final: R$ " + valorFinalDoServico();
    }
    
    

    
    
}
