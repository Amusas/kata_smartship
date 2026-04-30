import re

with open('backend/build.gradle.kts', 'r') as f:
    content = f.read()

if 'jacoco' not in content:
    content = content.replace('plugins {', 'plugins {\n    jacoco')
    
    jacoco_config = """
jacoco {
    toolVersion = "0.8.12"
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(true)
    }
}
"""
    if 'jacocoTestReport' not in content:
        # replace existing tasks.test if any
        if 'tasks.withType<Test> {' in content:
             content = re.sub(r'tasks\.withType<Test>\s*\{[^}]*\}', '', content)
        content += jacoco_config
    
    with open('backend/build.gradle.kts', 'w') as f:
        f.write(content)
