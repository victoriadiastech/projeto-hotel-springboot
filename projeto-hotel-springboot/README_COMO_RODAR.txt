PROJETO HOTEL SPRING BOOT

Sistema web de gestão hoteleira desenvolvido em Java com Spring Boot.

Nome da pasta: projeto-hotel-springboot
Nome do sistema: Hotel
Pacote Java: com.desenvolvimento.hotel
Porta: 8081
Banco: hotel_springboot
Usuário do MySQL: root
Senha do MySQL: vazia

COMO RODAR
1. Extraia o arquivo ZIP em C:\projeto-hotel-springboot
2. Abra a pasta no VS Code.
3. Confirme se o terminal está na pasta onde aparece o arquivo pom.xml.
4. Ligue o MySQL no XAMPP.
5. Confira as configurações do banco no arquivo:

src/main/resources/application.properties

As configurações devem estar assim:

spring.datasource.url=jdbc:mysql://localhost:3306/hotel_springboot
spring.datasource.username=root
spring.datasource.password=
server.port=8081

6. No VS Code, abra o terminal e confirme se ele está na pasta onde aparece o arquivo pom.xml.
7. Execute o projeto com o Maven:

& "C:\Users\apache-maven-3.9.16\bin\mvn.cmd" clean spring-boot

8. Depois que o sistema iniciar, acesse no navegador:

http://localhost:8081

LOGIN PADRÃO

E-mail: admin@hotel.com
Senha: 123456




