package ru.otus.hw.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "comments")
@ToString(exclude = "book")
@EqualsAndHashCode(exclude = "book")
public class Comment {

    @Id
    private long id;

    private String text;

    @Transient
    private Book book;

    @Column("book_id")
    private Long bookId;

}
