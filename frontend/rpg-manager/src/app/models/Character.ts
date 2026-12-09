import { Attribute } from "./Attributes";
import { SkillType } from "./SkillType";

export class Character{
    name: string;
    level:number
    backstory:string;
    classId:number;
    bibliographyId:number;
    ancestryId:number;
    primaryAttribute: Attribute;
    ancestryFreeBoosts: Attribute[];
    bibliographyAttribute: Attribute | null;
    attributes:Record<Attribute, number>;
    skillsExtra:SkillType[];
    constructor(name: string,level:number,backstory:string, classId:number, bibliographyId:number, ancestryId:number, primaryAttribute:Attribute, attributes:Record<Attribute, number>,skills:SkillType[], ancestryFreeBoosts:Attribute[], bibliographyAttribute: Attribute | null) {
        this.name = name;
        this.level = level;
        this.backstory = backstory;
        this.classId = classId;
        this.bibliographyId = bibliographyId;
        this.ancestryId = ancestryId;
        this.primaryAttribute = primaryAttribute;
        this.ancestryFreeBoosts = ancestryFreeBoosts;
        this.bibliographyAttribute = bibliographyAttribute;
        this.attributes = attributes;
        this.skillsExtra = skills
    }
}
