package beans;

import java.util.Objects;

/** Dados editáveis de um produto. A igualdade considera todos os campos. */
public class BeanProduto {

    private Long codigo;
    private String nome;
    private String unidade;
    private double quantidade;
    private double preco;
    private String categoria;

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoria, codigo, nome, preco, quantidade, unidade);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        BeanProduto other = (BeanProduto) obj;
        return Objects.equals(categoria, other.categoria)
                && Objects.equals(codigo, other.codigo)
                && Objects.equals(nome, other.nome)
                && Double.compare(preco, other.preco) == 0
                && Double.compare(quantidade, other.quantidade) == 0
                && Objects.equals(unidade, other.unidade);
    }

    @Override
    public String toString() {
        return "BeanProduto [codigo=" + codigo + ", nome=" + nome + ", unidade=" + unidade + ", quantidade="
                + quantidade + ", preco=" + preco + ", categoria=" + categoria + "]";
    }

}
