package app.quiz.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "keyword")
public class Keyword {

    @Id
    private String id;

    @Column(name = "category_id", nullable = false)
    private String categoryId;

    @Column(nullable = false)
    private String name;

    @Column(name = "concept_md", nullable = false)
    private String conceptMd;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Keyword() {
    }

    public Keyword(String id, String categoryId, String name, String conceptMd, int sortOrder) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.conceptMd = conceptMd;
        this.sortOrder = sortOrder;
    }

    public String getId() { return id; }
    public String getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getConceptMd() { return conceptMd; }
    public int getSortOrder() { return sortOrder; }

    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public void setName(String name) { this.name = name; }
    public void setConceptMd(String conceptMd) { this.conceptMd = conceptMd; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
