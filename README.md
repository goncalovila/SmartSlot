# SmartSlot : Parking made simple

## brief description

O projeto consiste no **desenvolvimento de uma plataforma web para a gestão de estacionamentos privados** (ex: shoppings, centros comerciais, empresas), destinada tanto a clientes do estacionamento como aos respetivos gestores. Nomeada **SmartSlot – Parking made simple**.
A plataforma disponibilizará as seguintes funcionalidades:

- Disponibilização de dados estatísticos sobre a utilização do estacionamento, permitindo monitorizar o seu funcionamento

- Fazer Registo e gestão de clientes com acesso exclusivo

- Visualização de um mapa do estacionamento, com o estado e ocupação dos lugares em tempo real

- Geração de alertas relativamente associados a situações de estacionamento abusivo



### Project Team:
| Role | Name | Number |
|------|------|--------|
| Team Manager | Gonçalo Figueiredo | 125990 |
| Product Owner | João Ribeiro | 119625 |
| Architect | Bernardo Santos | 125962 |
| DevOps master | Cristiane Moreno | 128076 |



### User Stores (12)
### cliente

- **US01** - Aceder a dashboard de disponibilidade dos lugares em tempo real

- **US02** - Consultar o histórico de ocupação de um 
parque

- **US03** - Registar e autenticar conta na plataforma

- **US04** - Aderir a um plano mensal de estacionamento


### Gestor

- **US05** - Criar e editar informações do parque de estacionamento

- **US06** - Definir o tipo e estado de cada lugar (livre, ocupado, etc)

- **US07** - Aceder a dashboard detalhada com os dados em tempo real

- **US08** - Receber alertas quando há um estacionamento abusivo

- **US09** - Definir visibilidade do parque (publico ou privado)

- **US10** - Convidar clientes para usar parque privado

- **US11** - Gerir clientes que têm subscrição mensal


### Administrador

- **US12** - Convidar novos gestores para a plataforma



### Arquitetura

O sistema ser composto por:
| Camada | Tecnologia |
|--------|------------|
| Data Source | Python (simulação de sensores) |
| Backend | Spring Boot |
| Frontend | React |
| Base de Dados | PostgreSQL |
| Message Broker | A definir |



### Divisão de Protótipos (Figma)

| Membros | User Stories | Story Points |
|--------|--------------|--------------|
| Bernardo Santos | US12, US11, US10 | 9 |
| Cristiane Moreno | US05, US04, US08 | 7 |
| Gonçalo Figueiredo | US07, US02 | 8 |
| João Ribeiro | US01, US03, US09, US06 | 8 |



### Link Figma

- 

### Instruções para correr o projeto .......fazer depois (opcional)
### Badges (opcional, fica bonito)...........fazer depois(opcional)