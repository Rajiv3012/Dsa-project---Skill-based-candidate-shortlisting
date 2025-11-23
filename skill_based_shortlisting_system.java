import java.util.*;

// Simple Candidate class
class Candidate {
    private String name;
    private String email;
    private Map<String, Integer> skills;
    private int experience;
    
    
    public Candidate(String name, String email, int experience) {
        this.name = name;
        this.email = email;
        this.experience = experience;
        this.skills = new HashMap<>();
    }
    
    public void addSkill(String skillName, int level) {
        skills.put(skillName.toLowerCase().trim(), level);
    }
    
    public boolean hasSkill(String skillName) {
        return skills.containsKey(skillName.toLowerCase().trim());
    }
    
    public int getSkillLevel(String skillName) {
        return skills.getOrDefault(skillName.toLowerCase().trim(), 0);
    }
    
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getExperience() { return experience; }
    public Map<String, Integer> getSkills() { return skills; }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %d years exp - Skills: %s", 
                           name, email, experience, skills);
    }
}

// Simple Job Requirement class
class JobRequirement {
    private String skillName;
    private int requiredLevel;
    private double weight;
    
    public JobRequirement(String skillName, int requiredLevel, double weight) {
        this.skillName = skillName.toLowerCase().trim();
        this.requiredLevel = requiredLevel;
        this.weight = weight;
    }
    
    public String getSkillName() { return skillName; }
    public int getRequiredLevel() { return requiredLevel; }
    public double getWeight() { return weight; }
    
    @Override
    public String toString() {
        return String.format("%s (Level: %d, Weight: %.1f)", 
                           skillName, requiredLevel, weight);
    }
}

// Scored candidate for ranking
class ScoredCandidate implements Comparable<ScoredCandidate> {
    private Candidate candidate;
    private double score;
    
    public ScoredCandidate(Candidate candidate, double score) {
        this.candidate = candidate;
        this.score = score;
    }
    
    @Override
    public int compareTo(ScoredCandidate other) {
        return Double.compare(other.score, this.score); // Higher score first
    }
    
    public Candidate getCandidate() { return candidate; }
    public double getScore() { return score; }
}

// Main System class
class SkillBasedShortlistingSystem {
    private List<Candidate> candidates;
    private Scanner sc;
    
    public SkillBasedShortlistingSystem() {
        this.candidates = new ArrayList<>();
        this.sc = new Scanner(System.in);
    }
    
    // Add candidate through user input
    public void addCandidate() {
        System.out.println("\n=== ADD NEW CANDIDATE ===");
        
        System.out.print("Enter candidate name: ");
        String name = sc.nextLine().trim();
        
        System.out.print("Enter candidate email: ");
        String email = sc.nextLine().trim();
        
        System.out.print("Enter years of experience: ");
        int experience = sc.nextInt();
        sc.nextLine(); // consume newline
        
        Candidate candidate = new Candidate(name, email, experience);
        
        System.out.println("Enter skills (type 'done' when finished):");
        while (true) {
            System.out.print("Skill name (or 'done'): ");
            String skillName = sc.nextLine().trim();
            
            if (skillName.equalsIgnoreCase("done")) {
                break;
            }
            
            System.out.print("Skill level (1-5): ");
            int level = sc.nextInt();
            sc.nextLine(); // consume newline
            
            if (level >= 1 && level <= 5) {
                candidate.addSkill(skillName, level);
                System.out.println("Added: " + skillName + " (Level " + level + ")");
            } 
            else System.out.println("Invalid level! Please enter 1-5.");
            
        }
        
        candidates.add(candidate);
        System.out.println("Candidate added successfully!");
    }
    
    // Get job requirements through user input
    public List<JobRequirement> getJobRequirements() {
        System.out.println("\n=== DEFINE JOB REQUIREMENTS ===");
        List<JobRequirement> requirements = new ArrayList<>();
        
        System.out.println("Enter job requirements (type 'done' when finished):");
        double totalWeight = 0.0;
        
        while (true) {
            System.out.print("Required skill name (or 'done'): ");
            String skillName = sc.nextLine().trim();
            
            if (skillName.equalsIgnoreCase("done")) {
                break;
            }
            
            System.out.print("Required level (1-5): ");
            int level = sc.nextInt();
            
            System.out.print("Importance weight (0.1-1.0): ");
            double weight = sc.nextDouble();
            sc.nextLine(); // consume newline
            
            if (level >= 1 && level <= 5 && weight >= 0.1 && weight <= 1.0) {
                requirements.add(new JobRequirement(skillName, level, weight));
                totalWeight += weight;
                System.out.println("Added requirement: " + skillName + " (Level " + level + ", Weight " + weight + ")");
            } else {
                System.out.println("Invalid input! Level should be 1-5, weight should be 0.1-1.0");
            }
        }
        
        System.out.printf("Total weight: %.1f%n", totalWeight);
        return requirements;
    }
    
    // Calculate match score for a candidate
    private double calculateMatchScore(Candidate candidate, List<JobRequirement> requirements) {
        double totalScore = 0.0;
        double totalWeight = 0.0;
        
        for (JobRequirement req : requirements) {
            totalWeight += req.getWeight();
            
            if (candidate.hasSkill(req.getSkillName())) {
                int candidateLevel = candidate.getSkillLevel(req.getSkillName());
                int requiredLevel = req.getRequiredLevel();
                
                // Calculate match percentage
                double matchPercentage = Math.min((double) candidateLevel / requiredLevel, 1.0);
                
                // Bonus for exceeding requirements
                if (candidateLevel > requiredLevel) {
                    matchPercentage = Math.min(1.0 + (candidateLevel - requiredLevel) * 0.1, 1.5);
                }
                
                totalScore += matchPercentage * req.getWeight();
            }
        }
        
        return totalWeight > 0 ? (totalScore / totalWeight) * 100 : 0;
    }
    
    // Shortlist candidates
    public List<ScoredCandidate> shortlistCandidates(List<JobRequirement> requirements, int topN) {
        PriorityQueue<ScoredCandidate> queue = new PriorityQueue<>();
        
        for (Candidate candidate : candidates) {
            double score = calculateMatchScore(candidate, requirements);
            queue.offer(new ScoredCandidate(candidate, score));
        }
        
        List<ScoredCandidate> shortlist = new ArrayList<>();
        int count = Math.min(topN, queue.size());
        
        for (int i = 0; i < count; i++) {
            shortlist.add(queue.poll());
        }
        
        return shortlist;
    }
    
    // Display all candidates
    public void displayAllCandidates() {
        System.out.println("\n=== ALL CANDIDATES ===");
        if (candidates.isEmpty()) {
            System.out.println("No candidates in the system.");
            return;
        }
        
        for (int i = 0; i < candidates.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, candidates.get(i));
        }
    }
    
    // Display shortlisted candidates
    public void displayShortlist(List<ScoredCandidate> shortlist) {
        System.out.println("\n=== SHORTLISTED CANDIDATES ===");
        if (shortlist.isEmpty()) {
            System.out.println("No candidates match the requirements.");
            return;
        }
        
        System.out.println("Rank | Score | Candidate Details");
        System.out.println("-----|-------|------------------");
        
        for (int i = 0; i < shortlist.size(); i++) {
            ScoredCandidate sc = shortlist.get(i);
            System.out.printf("%4d | %5.1f%% | %s%n", 
                            i + 1, sc.getScore(), sc.getCandidate());
        }
    }
    
    // Add some sample candidates for quick testing
    public void addSampleCandidates() {
        System.out.println("Adding sample candidates...");
        
        Candidate c1 = new Candidate("Alice Johnson", "alice@email.com", 5);
        c1.addSkill("Java", 4);
        c1.addSkill("Spring", 3);
        c1.addSkill("MySQL", 4);
        c1.addSkill("Git", 3);
        candidates.add(c1);