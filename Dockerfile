FROM amazoncorretto:21-alpine-jdk
COPY target/*.jar github-proxy.jar
ENTRYPOINT ["java", "-jar","/github-proxy.jar"]