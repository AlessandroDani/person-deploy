package com.example.deploy.service;

import com.example.deploy.exception.PersonNotFoundException;
import com.example.deploy.model.PersonDynamo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonServiceDynamoTest {

    @Mock
    private DynamoDbEnhancedClient enhancedClient;

    @Mock
    private DynamoDbTable<PersonDynamo> personTable;

    private PersonServiceDynamo service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        when(enhancedClient.table(eq("UsersTable-test"), any(TableSchema.class))).thenReturn(personTable);
        service = new PersonServiceDynamo(enhancedClient, "UsersTable-test");
    }

    @Test
    @SuppressWarnings("unchecked")
    void updateUsesUpdateItemWithExistsConditionAndIgnoresNulls() {
        PersonDynamo input = new PersonDynamo("abc", "Ana María", "ana@x.com", null);
        PersonDynamo stored = new PersonDynamo("abc", "Ana María", "ana@x.com", "2026-01-10T10:00:00Z");
        when(personTable.updateItem(any(UpdateItemEnhancedRequest.class))).thenReturn(stored);

        PersonDynamo result = service.update(input);

        ArgumentCaptor<UpdateItemEnhancedRequest<PersonDynamo>> captor = ArgumentCaptor.forClass(UpdateItemEnhancedRequest.class);
        verify(personTable).updateItem(captor.capture());
        UpdateItemEnhancedRequest<PersonDynamo> request = captor.getValue();
        assertEquals(input, request.item());
        assertTrue(request.ignoreNulls());
        assertEquals("attribute_exists(id)", request.conditionExpression().expression());
        assertEquals("2026-01-10T10:00:00Z", result.getCreatedAt());
    }

    @Test
    @SuppressWarnings("unchecked")
    void updateThrowsNotFoundWhenItemDoesNotExist() {
        when(personTable.updateItem(any(UpdateItemEnhancedRequest.class)))
                .thenThrow(ConditionalCheckFailedException.builder().message("The conditional request failed").build());

        PersonDynamo input = new PersonDynamo("zzz", "Nadie", "nadie@x.com", null);

        assertThrows(PersonNotFoundException.class, () -> service.update(input));
    }

    @Test
    void deleteRemovesExistingItem() {
        when(personTable.deleteItem(any(Key.class))).thenReturn(new PersonDynamo("abc", "Ana", "ana@x.com", null));

        service.delete("abc");

        ArgumentCaptor<Key> captor = ArgumentCaptor.forClass(Key.class);
        verify(personTable).deleteItem(captor.capture());
        assertEquals("abc", captor.getValue().partitionKeyValue().s());
    }

    @Test
    void deleteThrowsNotFoundWhenNothingWasDeleted() {
        when(personTable.deleteItem(any(Key.class))).thenReturn(null);

        assertThrows(PersonNotFoundException.class, () -> service.delete("zzz"));
    }
}
