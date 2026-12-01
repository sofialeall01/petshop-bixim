package model;

import java.time.LocalDate;

public class ServicoPrestado {
    private int id;
    private LocalDate data;
    private double valorCobrado;
    // Agregação: Os objetos vêm de fora prontos
    private Pet pet;
    private Servico servico;

	public ServicoPrestado() {
	}

	public ServicoPrestado(int id, LocalDate data, double valorCobrado, Pet pet, Servico servico) {
        this.id = id;
        this.data = data;
        this.valorCobrado = valorCobrado;
        this.pet = pet;
        this.servico = servico;
    }

    public int getId() {
		return id;
	}


	public void setId(int id) {
		this.id = id;
	}


	public Servico getServico() {
		return servico;
	}


	public void setServico(Servico servico) {
		this.servico = servico;
	}


	public LocalDate getData() {
		return data;
	}


	public void setData(LocalDate data) {
		this.data = data;
	}


	public double getValorCobrado() {
		return valorCobrado;
	}


	public void setValorCobrado(double valorCobrado) {
		this.valorCobrado = valorCobrado;
	}


	public Pet getPet() {
		return pet;
	}

	public void setPet(Pet pet) {
		this.pet = pet;
	}

	//metodo novo pra evitar navegar entre gets
	public String getNomeDonoPet(){
		return getPet().getNomeDono();
	}

	public int getDiasDaExecucaoDoServico() {
    if (this.data == null) {
        return 0;
    }
    
    // Converte e subtrai os dias, forçando o retorno para int
    long dias = LocalDate.now().toEpochDay() - this.data.toEpochDay();
    return (int) dias;
	//O método toEpochDay() da classe LocalDate do Java serve para converter uma data em um número inteiro (long) 
	//que representa a quantidade exata de dias que se passaram desde o "Epoch" (ponto de origem do tempo no Java).
}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
		result = prime * result + ((servico == null) ? 0 : servico.hashCode());
		result = prime * result + ((data == null) ? 0 : data.hashCode());
		long temp;
		temp = Double.doubleToLongBits(valorCobrado);
		result = prime * result + (int) (temp ^ (temp >>> 32));
		result = prime * result + ((pet == null) ? 0 : pet.hashCode());
		return result;
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ServicoPrestado other = (ServicoPrestado) obj;
		if (id != other.id)
			return false;
		if (servico == null) {
			if (other.servico != null)
				return false;
		} else if (!servico.equals(other.servico))
			return false;
		if (data == null) {
			if (other.data != null)
				return false;
		} else if (!data.equals(other.data))
			return false;
		if (Double.doubleToLongBits(valorCobrado) != Double.doubleToLongBits(other.valorCobrado))
			return false;
		if (pet == null) {
			if (other.pet != null)
				return false;
		} else if (!pet.equals(other.pet))
			return false;
		return true;
	}


	@Override
	public String toString() {
		 return "ServicoPrestado id:" + id + ", servico:" + servico + ", data:" + data + ", valorCobrado:"
				+ valorCobrado + ", pet:" + pet + "";
	}
    
    
    

}
