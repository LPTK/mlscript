package mlscript.generated;
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DecentModule {
  private DecentModule() {}
  public static class Decent {
    static { DecentModule.$init(); }
    private hkmc2.syntax.descent.Context context;
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> rest;
    public Decent(hkmc2.syntax.descent.Context context$1) {
      this.context = context$1;
      this.rest = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
    }
    private scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> take() {
      scala.Tuple2 head$2 = null;
      head$2 = this.rest.head();
      this.rest = ((scala.collection.immutable.List) (this.rest.tail()));
      return head$2;
    }
    private Boolean boundary() {
      Boolean scrut$3 = null;
      hkmc2.syntax.Stroken scrut$4 = null;
      scrut$3 = this.rest.isEmpty();
      Object match$5 = scrut$3;
      if (MlsRuntime.same(match$5, true)) {
        return true;
      }
      else {
        scrut$4 = this.rest.head()._1();
        Object match$6 = scrut$4;
        if (match$6 instanceof hkmc2.syntax.NEWLINE$) {
          return true;
        }
        else if (match$6 instanceof hkmc2.syntax.COMMA$) {
          return true;
        }
        else {
          return false;
        }
      }
    }
    private scala.collection.immutable.List<hkmc2.syntax.Tree> items(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$7, hkmc2.syntax.descent.Kind grammar$8) {
      scala.collection.immutable.List saved$9 = null;
      hkmc2.syntax.descent.Items trees$10 = null;
      saved$9 = this.rest;
      this.rest = input$7;
      trees$10 = this.context.items();
      lbl$11: while (true) {
        Boolean scrut$12 = null;
        Boolean scrut$13 = null;
        scala.Tuple2 sep$14 = null;
        hkmc2.syntax.Stroken scrut$15 = null;
        scala.collection.immutable.List inner$16 = null;
        Boolean scrut$17 = null;
        Boolean scrut$18 = null;
        Boolean scrut$19 = null;
        Object tmp$20 = null;
        hkmc2.syntax.Tree tmp$21 = null;
        scrut$12 = this.rest.isEmpty();
        Object match$22 = scrut$12;
        if (MlsRuntime.same(match$22, false)) {
          scrut$13 = this.boundary();
          Object match$23 = scrut$13;
          if (MlsRuntime.same(match$23, true)) {
            sep$14 = this.take();
            scrut$15 = ((hkmc2.syntax.Stroken) (sep$14._1()));
            Object match$24 = scrut$15;
            if (match$24 instanceof hkmc2.syntax.COMMA$) {
              scrut$18 = this.rest.isEmpty();
              Object match$25 = scrut$18;
              if (MlsRuntime.same(match$25, false)) {
                inner$16 = this.context.indented(this.rest.head()._1());
                scrut$17 = inner$16.isEmpty();
                Object match$26 = scrut$17;
                if (MlsRuntime.same(match$26, false)) {
                  tmp$20 = ((scala.collection.SeqOps) (inner$16)).appendedAll(((scala.collection.IterableOnce) (this.rest.tail())));
                  this.rest = ((scala.collection.immutable.List) (tmp$20));
                  continue lbl$11;
                }
                else {
                  continue lbl$11;
                }
              }
              else {
                continue lbl$11;
              }
            }
            else {
              continue lbl$11;
            }
          }
          else {
            tmp$21 = this.parse(grammar$8, 0);
            trees$10.add(tmp$21);
            scrut$19 = this.boundary();
            Object match$27 = scrut$19;
            if (MlsRuntime.same(match$27, false)) {
              this.context.separated(this.rest);
              lbl$28: while (true) {
                Boolean scrut$29 = null;
                scrut$29 = this.boundary();
                Object match$30 = scrut$29;
                if (MlsRuntime.same(match$30, false)) {
                  MlsRuntime.discard(this.take());
                  continue lbl$28;
                }
                else {
                }
                break;
              }
              continue lbl$11;
            }
            else {
              continue lbl$11;
            }
          }
        }
        else {
        }
        break;
      }
      this.rest = saved$9;
      return trees$10.result();
    }
    private hkmc2.syntax.Tree parse(hkmc2.syntax.descent.Kind grammar$31, Integer power$32) {
      scala.Option choice$33 = null;
      Boolean scrut$34 = null;
      hkmc2.syntax.Tree first$35 = null;
      Boolean scrut$36 = null;
      scala.Tuple2 tmp$37 = null;
      scala.Option tmp$38 = null;
      choice$33 = grammar$31.start(this.rest.head()._1());
      scrut$34 = choice$33.isEmpty();
      Object match$39 = scrut$34;
      if (MlsRuntime.same(match$39, true)) {
        tmp$37 = this.take();
        return this.context.unexpected(tmp$37);
      }
      else {
        tmp$38 = scala.Option.empty();
        first$35 = this.read(((hkmc2.syntax.descent.Production) (choice$33.get())), tmp$38);
        scrut$36 = ((hkmc2.syntax.descent.Production) (choice$33.get())).delimited();
        Object match$40 = scrut$36;
        if (MlsRuntime.same(match$40, true)) {
          return first$35;
        }
        else {
          return this.climb(first$35, grammar$31, power$32);
        }
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$41, hkmc2.syntax.descent.Kind grammar$42, Integer power$43) {
      hkmc2.syntax.Tree acc$44 = null;
      Boolean more$45 = null;
      acc$44 = first$41;
      more$45 = true;
      lbl$46: while (true) {
        scala.collection.immutable.List at$47 = null;
        hkmc2.syntax.Stroken t$48 = null;
        scala.Option choice$49 = null;
        Boolean scrut$50 = null;
        Boolean scrut$51 = null;
        Boolean scrut$52 = null;
        Object scrut$53 = null;
        scala.collection.immutable.List inner$54 = null;
        Boolean scrut$55 = null;
        Boolean scrut$56 = null;
        Boolean scrut$57 = null;
        scala.collection.immutable.List tmp$58 = null;
        Integer tmp$59 = null;
        scala.Some tmp$60 = null;
        hkmc2.syntax.Tree tmp$61 = null;
        Object match$62 = more$45;
        if (MlsRuntime.same(match$62, true)) {
          scrut$57 = this.rest.isEmpty();
          Object match$63 = scrut$57;
          if (MlsRuntime.same(match$63, false)) {
            at$47 = this.aligned();
            t$48 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$47.head()))._1()));
            choice$49 = grammar$42.next(t$48);
            scrut$50 = grammar$42.follows(acc$44, ((scala.Tuple2) (at$47.head())));
            Object match$64 = scrut$50;
            if (MlsRuntime.same(match$64, false)) {
              more$45 = false;
              continue lbl$46;
            }
            else {
              scrut$51 = choice$49.isDefined();
              $03c3$0024x$65: {
                Object match$66 = scrut$51;
                if (MlsRuntime.same(match$66, true)) {
                  tmp$59 = ((hkmc2.syntax.descent.Production) (choice$49.get())).leftPower(t$48);
                  scrut$53 = (tmp$59 > power$43);
                  Object match$67 = scrut$53;
                  if (MlsRuntime.same(match$67, true)) {
                    scrut$52 = this.continues(grammar$42);
                    Object match$68 = scrut$52;
                    if (MlsRuntime.same(match$68, true)) {
                      this.rest = at$47;
                      tmp$60 = new scala.Some(acc$44);
                      tmp$61 = this.read(((hkmc2.syntax.descent.Production) (choice$49.get())), tmp$60);
                      acc$44 = tmp$61;
                      break $03c3$0024x$65;
                    }
                    else {
                    }
                  }
                  else {
                  }
                }
                inner$54 = this.context.indented(t$48);
                scrut$55 = inner$54.isEmpty();
                Object match$69 = scrut$55;
                if (MlsRuntime.same(match$69, false)) {
                  scrut$56 = this.extendsAt(inner$54, grammar$42, power$43);
                  Object match$70 = scrut$56;
                  if (MlsRuntime.same(match$70, true)) {
                    tmp$58 = this.context.join(inner$54, grammar$42, ((scala.collection.immutable.List) (at$47.tail())));
                    this.rest = tmp$58;
                  }
                  else {
                    more$45 = false;
                  }
                }
                else {
                  more$45 = false;
                }
              }
              continue lbl$46;
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      return acc$44;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$71 = null;
      hkmc2.syntax.Stroken scrut$72 = null;
      scrut$71 = this.rest.isEmpty();
      Object match$73 = scrut$71;
      if (MlsRuntime.same(match$73, false)) {
        scrut$72 = this.rest.head()._1();
        Object match$74 = scrut$72;
        if (match$74 instanceof hkmc2.syntax.NEWLINE$) {
          return ((scala.collection.immutable.List) (this.rest.tail()));
        }
        else {
          return this.rest;
        }
      }
      else {
        return this.rest;
      }
    }
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$75) {
      hkmc2.syntax.Stroken scrut$76 = null;
      hkmc2.syntax.Stroken t$77 = null;
      scala.Option tmp$78 = null;
      scala.Option tmp$79 = null;
      scrut$76 = this.rest.head()._1();
      Object match$80 = scrut$76;
      if (match$80 instanceof hkmc2.syntax.NEWLINE$) {
        t$77 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$78 = grammar$75.start(t$77);
        Object match$81 = tmp$78.isEmpty();
        if (MlsRuntime.same(match$81, true)) {
          tmp$79 = GrammarModule.Grammar.statement.start(t$77);
          return tmp$79.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$82, hkmc2.syntax.descent.Kind grammar$83, Integer power$84) {
      hkmc2.syntax.Stroken t$85 = null;
      scala.Option choice$86 = null;
      Boolean scrut$87 = null;
      Integer tmp$88 = null;
      t$85 = tokens$82.head()._1();
      choice$86 = grammar$83.next(t$85);
      scrut$87 = choice$86.isDefined();
      Object match$89 = scrut$87;
      if (MlsRuntime.same(match$89, true)) {
        tmp$88 = ((hkmc2.syntax.descent.Production) (choice$86.get())).leftPower(t$85);
        return (tmp$88 > power$84);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$90, scala.Option<hkmc2.syntax.Tree> lhs$91) {
      scala.Tuple2 head$92 = null;
      Boolean scrut$93 = null;
      hkmc2.syntax.descent.Parts parts$94 = null;
      Object i$95 = null;
      scala.collection.immutable.List tmp$96 = null;
      scala.collection.immutable.List tmp$97 = null;
      head$92 = this.take();
      scrut$93 = rule$90.inside().isDefined();
      Object match$98 = scrut$93;
      if (MlsRuntime.same(match$98, true)) {
        tmp$96 = this.context.contents(((hkmc2.syntax.Stroken) (head$92._1())));
        tmp$97 = this.items(tmp$96, rule$90.inside().get());
      }
      else {
        tmp$97 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$94 = new hkmc2.syntax.descent.Parts(head$92, lhs$91, tmp$97, rule$90.size());
      i$95 = 0;
      lbl$99: while (true) {
        Object scrut$100 = null;
        hkmc2.syntax.descent.Step step$101 = null;
        Integer p$102 = null;
        Boolean scrut$103 = null;
        Boolean scrut$104 = null;
        Boolean tmp$105 = null;
        hkmc2.syntax.Tree tmp$106 = null;
        Object tmp$107 = null;
        scrut$100 = (((Number) (i$95)).doubleValue() < rule$90.size());
        Object match$108 = scrut$100;
        if (MlsRuntime.same(match$108, true)) {
          step$101 = rule$90.step(((Integer) (i$95)));
          p$102 = rule$90.rightPower(((hkmc2.syntax.Stroken) (head$92._1())), step$101);
          scrut$103 = step$101.marker().isDefined();
          Object match$109 = scrut$103;
          if (MlsRuntime.same(match$109, true)) {
            MlsRuntime.discard(this.clause(step$101, head$92, p$102, parts$94, ((Integer) (i$95))));
          }
          else {
            scrut$104 = step$101.optional();
            Object match$110 = scrut$104;
            if (MlsRuntime.same(match$110, false)) {
              tmp$106 = this.operand(step$101.kind(), p$102, head$92);
              parts$94.put(((Integer) (i$95)), head$92, tmp$106);
            }
            else {
              tmp$105 = this.canStart(step$101.kind());
              Object match$111 = tmp$105;
              if (MlsRuntime.same(match$111, true)) {
                tmp$106 = this.operand(step$101.kind(), p$102, head$92);
                parts$94.put(((Integer) (i$95)), head$92, tmp$106);
              }
              else {
              }
            }
          }
          tmp$107 = MlsRuntime.add(i$95, 1);
          i$95 = tmp$107;
          continue lbl$99;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$90, parts$94);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$112) {
      Boolean scrut$113 = null;
      scala.Option tmp$114 = null;
      scrut$113 = this.boundary();
      Object match$115 = scrut$113;
      if (MlsRuntime.same(match$115, true)) {
        return false;
      }
      else {
        tmp$114 = grammar$112.start(this.rest.head()._1());
        return tmp$114.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$116, Integer power$117, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$118) {
      Boolean scrut$119 = null;
      Boolean scrut$120 = null;
      hkmc2.syntax.Stroken scrut$121 = null;
      Boolean scrut$122 = null;
      scala.Option tmp$123 = null;
      scrut$119 = this.rest.isEmpty();
      Object match$124 = scrut$119;
      if (MlsRuntime.same(match$124, false)) {
        scrut$121 = this.rest.head()._1();
        Object match$125 = scrut$121;
        if (match$125 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$123 = grammar$116.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$120 = tmp$123.isDefined();
          Object match$126 = scrut$120;
          if (MlsRuntime.same(match$126, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$122 = this.boundary();
      Object match$127 = scrut$122;
      if (MlsRuntime.same(match$127, true)) {
        return this.context.expected(grammar$116.name(), this.rest, after$118);
      }
      else {
        return this.parse(grammar$116, power$117);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$128, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$129, Integer power$130, hkmc2.syntax.descent.Parts parts$131, Integer i$132) {
      scala.collection.immutable.List at$133 = null;
      Boolean scrut$134 = null;
      scala.Tuple2 marker$135 = null;
      Boolean scrut$136 = null;
      Boolean scrut$137 = null;
      hkmc2.syntax.Tree tmp$138 = null;
      hkmc2.syntax.Tree tmp$139 = null;
      at$133 = this.aligned();
      scrut$134 = at$133.isEmpty();
      $03c3$0024x$140: {
        Object match$141 = scrut$134;
        if (MlsRuntime.same(match$141, false)) {
          scrut$136 = step$128.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$133.head()))._1())));
          Object match$142 = scrut$136;
          if (MlsRuntime.same(match$142, true)) {
            this.rest = at$133;
            marker$135 = this.take();
            tmp$139 = this.operand(step$128.kind(), power$130, marker$135);
            parts$131.put(i$132, marker$135, tmp$139);
            break $03c3$0024x$140;
          }
          else {
          }
        }
        scrut$137 = step$128.optional();
        Object match$143 = scrut$137;
        if (MlsRuntime.same(match$143, false)) {
          tmp$138 = this.context.missingClause(step$128.marker().get(), at$133, parts$131);
          parts$131.put(i$132, head$129, tmp$138);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$144) {
      return this.items(input$144, GrammarModule.Grammar.statement);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$145 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
