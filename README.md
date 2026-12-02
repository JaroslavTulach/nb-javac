# Run the Latest Java Compiler on old JDKs!

_nb-javac_ is a backport of OpenJDK "javac", i.e., the Java compiler. _nbjavac_
takes sources from the latest JDK and backports them to run on JDK8+ or JDK21+, etc.
It allows to run the latest OpenJDK compiler on older JDKs - as old
as JDK8 while being 1:1 identical with the official `javac`.
Use `nb-javac` to execute the latest Java language compiler on old
JDKs!

## Using nb-javac in a Maven project

To use _nb-javac_ in your own project, add the API and the implementation
dependencies. Use the same version for both; the `api` classifier selects the
shared API JAR and no classifier artifact stands for the _nb-javac_ implementation
capable to run on any JDK8 and newer:

```xml
<properties>
  <nbjavac.version>jdk-28+26</nbjavac.version>
</properties>
<dependencies>
  <dependency>
    <groupId>com.dukescript.nbjavac</groupId>
    <artifactId>nb-javac</artifactId>
    <version>${nbjavac.version}</version>
    <classifier>api</classifier>
  </dependency>
  <dependency>
    <groupId>com.dukescript.nbjavac</groupId>
    <artifactId>nb-javac</artifactId>
    <version>${nbjavac.version}</version>
  </dependency>
</dependencies>
```

There is also a JDK21+ version of the _nb-javac_ implementation ready for
applications that do not need compatibility with too old JDKs. 
The implementation is packaged into a separate JAR. This keeps the JDK 21+ artifact
smaller and free of `jdk8+` profile output. Use `<classifier>jdk21</classifier>`
in the second dependency to select such an implementation.

## Building nb-javac

Detailed description of the [build process](BUILD.md) is available in a
separate [development documentation](BUILD.md).

# References

- https://cwiki.apache.org/confluence/display/NETBEANS/Overview%3A+nb-javac
- https://cwiki.apache.org/confluence/display/NETBEANS/Release+Schedule

# Help
- Email jaroslav.tulach@apidesign.org - the NetBeans founder and maintainer of `nb-javac`.
- Subscribe or mail the dev@netbeans.apache.org list - Join development discussions, propose new ideas and connect with contributors.

# Contributing
See the  [Contributing Policy](./CONTRIBUTING.md)

# Security
See the  [Security Policy](./SECURITY.md)
