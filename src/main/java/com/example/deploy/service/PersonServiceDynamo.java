package com.example.deploy.service;

import com.example.deploy.exception.PersonNotFoundException;
import com.example.deploy.model.PersonDynamo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

@Service
public class PersonServiceDynamo {

    // Condición que DynamoDB evalúa en la misma operación de escritura: solo actúa si el ítem ya existe.
    static final Expression ITEM_EXISTS = Expression.builder()
            .expression("attribute_exists(id)")
            .build();

    private final DynamoDbTable<PersonDynamo> personTable;

    // TABLE_NAME llega como variable de entorno de la lambda; el valor por defecto sirve para correr en local.
    public PersonServiceDynamo(DynamoDbEnhancedClient enhancedClient,
                               @Value("${TABLE_NAME:UsersTable}") String tableName) {
        this.personTable = enhancedClient.table(tableName, TableSchema.fromBean(PersonDynamo.class));
    }

    /**
     * UpdateItem modifica solo los atributos que trae la persona (ignoreNulls), así que createdAt no se pierde.
     * Con la condición, un id inexistente no crea un usuario nuevo: DynamoDB rechaza la escritura y respondemos 404.
     */
    public PersonDynamo update(PersonDynamo person) {
        UpdateItemEnhancedRequest<PersonDynamo> request = UpdateItemEnhancedRequest.builder(PersonDynamo.class)
                .item(person)
                .ignoreNulls(true)
                .conditionExpression(ITEM_EXISTS)
                .build();
        try {
            return personTable.updateItem(request);
        } catch (ConditionalCheckFailedException e) {
            throw new PersonNotFoundException();
        }
    }

    /**
     * deleteItem devuelve el ítem que borró, o null si no había nada con esa clave.
     * Una sola llamada: sin consultar antes y sin carrera entre la consulta y el borrado.
     */
    public void delete(String id) {
        PersonDynamo deleted = personTable.deleteItem(Key.builder().partitionValue(id).build());
        if (deleted == null) {
            throw new PersonNotFoundException();
        }
    }
}
