FROM amazoncorretto:21-alpine
EXPOSE 80
COPY *.jar /app.jar
RUN apk add --no-cache ttf-dejavu
CMD java $JAVA_OPTS -jar /app.jar