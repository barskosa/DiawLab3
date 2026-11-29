package br.com.matriz.model;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

/** Uma disciplina cobrada do aluno no semestre. */
public record ItemCobranca(
        String ofertaId,
        String codigo,
        String disciplina,
        int creditos,
        TipoMatricula tipo,
        @Field(targetType = FieldType.DECIMAL128) BigDecimal valor) {
}
