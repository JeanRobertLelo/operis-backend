package fr.jrlelo.operis.entity;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name="projects")
public class Project {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="owner_id",nullable=false,updatable=false)
    private UserAccount owner;
    @Column(nullable=false,length=150) private String name;
    @Column(nullable=false,length=4000) private String description;
    @ManyToMany
    @JoinTable(name="project_members",joinColumns=@JoinColumn(name="project_id"),inverseJoinColumns=@JoinColumn(name="account_id"))
    private Set<UserAccount> members=new LinkedHashSet<>();
    @OneToMany(mappedBy="project",cascade=CascadeType.ALL,orphanRemoval=true)
    private List<Task> tasks=new ArrayList<>();
    @Column(nullable=false) private boolean archived;
    protected Project(){}
    public Project(UserAccount owner,String name,String description){
        this.owner=owner;this.name=name;this.description=description;members.add(owner);
    }
    public void update(String name,String description){if(name!=null)this.name=name;if(description!=null)this.description=description;}
    public void archive(){archived=true;}
    public void addMember(UserAccount account){members.add(account);}
    public void removeMember(Long id){members.removeIf(m->m.getId().equals(id));}
    public boolean hasMember(Long id){return members.stream().anyMatch(a->a.getId().equals(id));}
    public boolean isOwner(Long id){return owner.getId().equals(id);}
    public Long getId(){return id;}
    public UserAccount getOwner(){return owner;}
    public String getName(){return name;}
    public String getDescription(){return description;}
    public Set<UserAccount> getMembers(){return members;}
    public List<Task> getTasks(){return tasks;}
    public boolean isArchived(){return archived;}
}
