[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextLog

[سير العمل والخوارزمية (بالإنجليزية)](docs/WORKFLOW.md)

**وحدة NextLife.**

![NextLog · وحدة NextLife](assets/module-cover.webp)

## الدور في NextLife

يسجل الأحداث التشغيلية والأمنية المصرّح بها. والسجل ليس دليلًا على تحقق منفعة للناس.

### النطاق وتدابير الحماية

تُستخدم بيانات الأحداث الضرورية فقط ويُقيّد الوصول إلى السجلات. ولا يثبت السجل وحده تحقق منفعة للناس.

![NextLog · مخطط علاقات الوحدة](assets/module-relationships.shared.svg)

*يعرض المخطط علاقات التصميم، ولا يثبت وجود تكامل تشغيلي.*

## الوحدات ذات الصلة

- [NextRole](https://github.com/human-centered-computing/nextrole/blob/main/README.ar.md) · يحدد من يحق له تنفيذ كل إجراء، وضمن أي نطاق.
- [NextAI](https://github.com/human-centered-computing/nextai/blob/main/README.ar.md) · بنية تحتية مشتركة للنماذج والأدوات تتحقق من الصلاحيات والموافقات المطلوبة قبل تنفيذ الإجراءات.
- [NextAudit](https://github.com/human-centered-computing/nextaudit/blob/main/README.ar.md) · يدقّق بصورة مستقلة في الأدلة والإصدارات المعنية، ولا يتخذ قرارات الموافقة.

## الوثائق الحالية

> يبقى التنفيذ ومشروع Compose المحلي حاليًا في إطار العمل؛ ويُعد نقل المصدر والتحقق منه عملاً منفصلاً. لا يدّعي هذا المستودع وجود نشر عامل.
>
> [المواصفات المصدرية](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextLog/README.ar.md) · [التخطيط والتحليل](https://github.com/human-centered-computing/nextroadmap/tree/main/NextLog)

> **معيار التوطين:** الإنجليزية هي اللغة المرجعية والافتراضية والاحتياطية؛ والألمانية والتركية والعربية ترجمات إلزامية قابلة للاختيار. يجوز الاحتفاظ باللغات الإضافية الموجودة. راجع [سياسة HCC](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

## المستودع واعتماديات الوحدات

- **مستودع المنتج المستقل:** [NextLog](https://github.com/human-centered-computing/nextlog)
- [دليل مستودعات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.ar.md)

**الوحدات والمستودعات المرتبطة (مراجع تصميمية وليست دليلًا على تكامل عامل):**

- [NextID](https://github.com/human-centered-computing/nextid) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextID/README.ar.md)
- [NextRole](https://github.com/human-centered-computing/nextrole) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextRole/README.ar.md)
- [NextMonitor](https://github.com/human-centered-computing/nextmonitor) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextMonitor/README.ar.md)
- [NextAudit](https://github.com/human-centered-computing/nextaudit) · [مواصفات إطار العمل](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAudit/README.ar.md)

## الغرض

NextLog هو مساحة عمل تطبيق ضمن NextLife مخصصة لـسجلات التطبيقات والقياسات التشغيلية عن بعد والتحقيق في الأخطاء وجمع الأحداث الأمنية.

## معايير التصميم والقبول (مقترحة)

حدّد الأحداث المنظمة وحجب البيانات الحساسة والاحتفاظ بها والوصول وفق مبدأ الحد الأدنى من الصلاحيات. ميّز السجلات التشغيلية عن أدلة التدقيق المستقل.

## الهندسة المعمارية

تندرج هنا الإعدادات والواجهات والتكاملات الخاصة بالتطبيق. يجب أن تبقى مكونات Core المشتركة مفتوحة المصدر ذات إصدارات مستقلة، وأن تتم الإشارة إليها عبر [دليل Core المركزي](https://github.com/human-centered-computing/nextlife-framework/blob/main/Core/README.md) بدلًا من نسخها إلى هذه الوحدة.

## العمل الحالي والتنفيذ المحلي

تبقى [مساحة تطبيق NextLife الشخصية](https://github.com/muratdelen/NextLife/tree/main/apps/NextLog) مرجعًا تاريخيًا. يجب مراجعة التبعيات والتراخيص والخصوصية والأسرار قبل أي ترحيل إضافي.

تتضمن مساحة العمل الآن مشروع Compose مستقلًا. تُبنى الواجهة من `../NextLife/frontend` باستخدام إعدادات وقت التشغيل الخاصة بالوحدة من NextConfig الخاص. لكل نشر شبكته ودورة حياته المستقلتان. يُوصل إلى NextID عبر عنوان URL بدلًا من اعتماد Compose بين الوحدات.

يبني NextLog منتج التسجيل الخاص بالمستخدم في `backend/`، وقد رُحّل من المراجعة f8b19a813c419a636af01ccd95b5c187473301f2 مع الحفاظ على الملكية والمصدر. وهو ليس مكوّن Core مفتوح المصدر لطرف ثالث.

تُحفظ إعدادات حران حصريًا في [NextConfig](https://github.com/human-centered-computing/nextconfig/tree/main/harran.edu.tr). استخدم المشغّل `scripts/module.sh`. راجع [مصدر الترحيل](https://github.com/human-centered-computing/nextlife-framework/blob/main/migration-provenance.json). أُبلغ عن نجاح فحوص SSO/API المحلية في 30 نوفمبر 2026؛ ولا يُدّعى تحويل نظام الإنتاج. يبقى التنفيذ ومشروع Compose المحلي حاليًا في إطار العمل؛ ويُعد نقل المصدر والتحقق منه عملاً منفصلاً. لا يدّعي هذا المستودع وجود نشر عامل.
