# libs/

Jars that are not on a Maven repo. They are git-ignored; drop them in by hand.

| File | Where it comes from |
|---|---|
| `hexcasting-neoforge-1.21.1-0.12.0-devel-pre-68.jar` | https://ci.blamejared.com/job/petrakat/job/Hexcasting/job/1.21/68/ → `Neoforge/build/libs/` (the plain jar, not `-sources`/`-javadoc`) |
| `moreiotas-*.jar` | Unofficial NeoForge 1.21.1 MoreIotas port by c-Caelum (github.com/c-Caelum/Moreiotas-neoforge-1.21.1), built from its `main` with a small patch for Hex Casting pre-68 (`isTruthy(env)`, Patchouli 93). Original MoreIotas by Talia-12, MIT. |

PAUCAL 0.7.1-pre-27 is pulled from maven.blamejared.com with the same coordinates Hex Casting's own
1.21 build uses. If that ever fails, download it from Jenkins (petrakat/PAUCAL/1.21 #27), put it here and
replace the `paucal` line in build.gradle with `implementation fileTree(dir: 'libs', include: 'paucal-*.jar')`.
