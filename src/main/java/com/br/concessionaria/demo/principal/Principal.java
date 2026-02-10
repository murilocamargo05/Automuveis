package com.br.concessionaria.demo.principal;

import com.br.concessionaria.demo.model.Automovel;
import com.br.concessionaria.demo.model.Dados;
import com.br.concessionaria.demo.model.Modelos;
import com.br.concessionaria.demo.services.ConsumoApi;
import com.br.concessionaria.demo.services.ConverteDados;
import com.br.concessionaria.demo.services.TextoUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Principal {

    private Scanner scanner = new Scanner(System.in);
    private ConsumoApi consumoAPI = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    private final String ENDERECO = "https://parallelum.com.br/fipe/api/v1/";

    public void exibirMenu() {

        System.out.println("===== Opções =====");
        System.out.println("Carros");
        System.out.println("Caminhões");
        System.out.println("Motos");
        System.out.println("=================");
        System.out.print("Digite sua escolha: ");

        String opcao = TextoUtils.normalizar(scanner.nextLine());

        String tipoVeiculo;

        if (opcao.contains("carr")) {
            tipoVeiculo = "carros";
        } else if (opcao.contains("camin")) {
            tipoVeiculo = "caminhoes";
        } else if (opcao.contains("mot")) {
            tipoVeiculo = "motos";
        } else {
            System.out.println("Opção inválida!");
            return;
        }

        String urlMarcas = ENDERECO + tipoVeiculo + "/marcas";
        String json = consumoAPI.obterDados(urlMarcas);

        List<Dados> marcas = conversor.obterLista(json, Dados.class);

        System.out.println("\nMarcas disponíveis:");
        marcas.stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.print("\nDigite o código da marca: ");
        String codigoMarca = scanner.nextLine();

        String urlModelos = urlMarcas + "/" + codigoMarca + "/modelos";
        json = consumoAPI.obterDados(urlModelos);

        Modelos modelos = conversor.obterDados(json, Modelos.class);

        System.out.println("\nModelos disponíveis:");
        modelos.modelos().stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.print("\nDigite um trecho do nome do modelo (ou Enter para ignorar): ");
        String filtro = TextoUtils.normalizar(scanner.nextLine());

        List<Dados> modelosFiltrados = modelos.modelos().stream()
                .filter(m -> TextoUtils.normalizar(m.marca()).contains(filtro))
                .toList();

        System.out.println("\nModelos encontrados:");
        modelosFiltrados.forEach(System.out::println);

        System.out.print("\nDigite o código do modelo desejado: ");
        String codigoModelo = scanner.nextLine();


        String urlAnos = urlMarcas + "/" + codigoMarca + "/modelos/" + codigoModelo + "/anos";
        json = consumoAPI.obterDados(urlAnos);

        List<Dados> anos = conversor.obterLista(json, Dados.class);

      
        List<Automovel> veiculos = new ArrayList<>();

        for (int i = 0; i < anos.size(); i++) {
            String urlVeiculo = urlAnos + "/" + anos.get(i).codigo();
            json = consumoAPI.obterDados(urlVeiculo);

            Automovel automovel = conversor.obterDados(json, Automovel.class);
            veiculos.add(automovel);
        }

        System.out.println("\nVeículos encontrados:");
        veiculos.forEach(System.out::println);
    }
}
