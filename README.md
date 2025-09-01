API de Consulta de Créditos
Visão Geral
Este projeto consiste em uma aplicação de backend desenvolvida com Spring Boot para gerenciar e consultar dados de créditos e notas fiscais de serviço (NFS-e). A aplicação se integra a um banco de dados PostgreSQL e utiliza Apache Kafka para um sistema de auditoria de consultas.

A solução é totalmente conteinerizada usando Docker e Docker Compose para garantir um ambiente de desenvolvimento e produção consistente e fácil de configurar.

Tecnologias
Backend: Java 17, Spring Boot 3.2.0

Banco de Dados: PostgreSQL

Mensageria: Apache Kafka

Conteinerização: Docker, Docker Compose

Frontend: Angular (comunica-se com a API de backend)

Pré-requisitos
Certifique-se de ter as seguintes ferramentas instaladas na sua máquina:

Docker

Git

Executando o Projeto
O projeto pode ser executado facilmente com um único comando usando o Docker Compose, que irá construir as imagens e iniciar todos os contêineres necessários (backend, frontend, postgres, zookeeper e kafka).

Clone o repositório:

git clone [https://github.com/emersoftluiz/api-de-consulta-de-creditos.git](https://github.com/emersoftluiz/api-de-consulta-de-creditos.git)
cd seu-repositorio

Inicie os contêineres:

Execute o comando abaixo no diretório raiz do projeto. Ele irá construir as imagens a partir dos Dockerfile e iniciar todos os serviços em segundo plano.

docker-compose up --build -d

Acessando a Aplicação
Após os contêineres estarem em execução, você pode acessar os serviços nos seguintes endereços:

Frontend (Angular):

http://localhost

Backend API (Swagger UI):

http://localhost:8080/swagger-ui.html

Funcionalidades do Desafio Adicional
A aplicação implementa um sistema de mensageria com Kafka para auditoria de consultas. Sempre que uma busca por NFS-e ou por Número de Crédito é realizada com sucesso no frontend, uma mensagem é publicada no tópico auditoria_consultas.

Para verificar as mensagens, você pode acessar o console do contêiner do Kafka e "escutar" o tópico:

Acesse o shell do contêiner do Kafka:

docker exec -it kafka /bin/bash

Dentro do shell, consuma as mensagens do tópico:

kafka-console-consumer --bootstrap-server localhost:9092 --topic auditoria_consultas --from-beginning

Agora, ao realizar uma consulta no frontend, você verá a mensagem de auditoria aparecer no seu terminal.

Estrutura do Projeto
credito-api/: Contém o código-fonte da API Spring Boot.

Dockerfile-backend: Dockerfile para construir a imagem da API.

Dockerfile-frontend: Dockerfile para construir a imagem do frontend.

docker-compose.yml: Orquestra e configura todos os serviços (backend, frontend, postgres, zookeeper, kafka).

nginx.conf: Configuração do Nginx para servir o frontend e atuar como proxy reverso para o backend.

README.md: Este arquivo.