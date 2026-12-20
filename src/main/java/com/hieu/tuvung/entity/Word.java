package com.hieu.tuvung.entity;

import jakarta.persistence.*;

/** Một thẻ từ vựng thuộc về một tài khoản (mỗi user có sổ từ riêng). */
@Entity
@Table(name = "words")
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @Column(nullable = false)
    private String term;        // Từ tiếng Nhật, vd: 進捗
    private String reading;     // Cách đọc, vd: しんちょく
    @Column(nullable = false)
    private String meaning;     // Nghĩa tiếng Việt
    private String exampleJp;   // Câu ví dụ tiếng Nhật
    private String exampleVi;   // Dịch câu ví dụ
    @Column(nullable = false)
    private String theme;       // Chủ đề
    private boolean learned = false;
    private boolean favorite = false;

    public Word() {}
    public Word(AppUser owner, String term, String reading, String meaning,
                String exampleJp, String exampleVi, String theme) {
        this.owner = owner; this.term = term; this.reading = reading;
        this.meaning = meaning; this.exampleJp = exampleJp;
        this.exampleVi = exampleVi; this.theme = theme;
    }

    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getReading() { return reading; }
    public void setReading(String reading) { this.reading = reading; }
    public String getMeaning() { return meaning; }
    public void setMeaning(String meaning) { this.meaning = meaning; }
    public String getExampleJp() { return exampleJp; }
    public void setExampleJp(String exampleJp) { this.exampleJp = exampleJp; }
    public String getExampleVi() { return exampleVi; }
    public void setExampleVi(String exampleVi) { this.exampleVi = exampleVi; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public boolean isLearned() { return learned; }
    public void setLearned(boolean learned) { this.learned = learned; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
}
