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
      scala.Tuple2 tmp$35 = null;
      scala.Option tmp$36 = null;
      hkmc2.syntax.Tree tmp$37 = null;
      choice$33 = grammar$31.start(this.rest.head()._1());
      scrut$34 = choice$33.isEmpty();
      Object match$38 = scrut$34;
      if (MlsRuntime.same(match$38, true)) {
        tmp$35 = this.take();
        return this.context.unexpected(tmp$35);
      }
      else {
        tmp$36 = scala.Option.empty();
        tmp$37 = this.read(((hkmc2.syntax.descent.Production) (choice$33.get())), tmp$36);
        return this.climb(tmp$37, grammar$31, power$32);
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$39, hkmc2.syntax.descent.Kind grammar$40, Integer power$41) {
      hkmc2.syntax.Tree acc$42 = null;
      Boolean more$43 = null;
      acc$42 = first$39;
      more$43 = true;
      lbl$44: while (true) {
        scala.collection.immutable.List at$45 = null;
        hkmc2.syntax.Stroken t$46 = null;
        scala.Option choice$47 = null;
        Boolean scrut$48 = null;
        Boolean scrut$49 = null;
        Boolean scrut$50 = null;
        Object scrut$51 = null;
        scala.collection.immutable.List inner$52 = null;
        Boolean scrut$53 = null;
        Boolean scrut$54 = null;
        Boolean scrut$55 = null;
        scala.collection.immutable.List tmp$56 = null;
        Integer tmp$57 = null;
        scala.Some tmp$58 = null;
        hkmc2.syntax.Tree tmp$59 = null;
        Object match$60 = more$43;
        if (MlsRuntime.same(match$60, true)) {
          scrut$55 = this.rest.isEmpty();
          Object match$61 = scrut$55;
          if (MlsRuntime.same(match$61, false)) {
            at$45 = this.aligned();
            t$46 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$45.head()))._1()));
            choice$47 = grammar$40.next(t$46);
            scrut$48 = grammar$40.follows(acc$42, ((scala.Tuple2) (at$45.head())));
            Object match$62 = scrut$48;
            if (MlsRuntime.same(match$62, false)) {
              more$43 = false;
              continue lbl$44;
            }
            else {
              scrut$49 = choice$47.isDefined();
              $03c3$0024x$63: {
                Object match$64 = scrut$49;
                if (MlsRuntime.same(match$64, true)) {
                  tmp$57 = ((hkmc2.syntax.descent.Production) (choice$47.get())).leftPower(t$46);
                  scrut$51 = (tmp$57 > power$41);
                  Object match$65 = scrut$51;
                  if (MlsRuntime.same(match$65, true)) {
                    scrut$50 = this.continues(grammar$40);
                    Object match$66 = scrut$50;
                    if (MlsRuntime.same(match$66, true)) {
                      this.rest = at$45;
                      tmp$58 = new scala.Some(acc$42);
                      tmp$59 = this.read(((hkmc2.syntax.descent.Production) (choice$47.get())), tmp$58);
                      acc$42 = tmp$59;
                      break $03c3$0024x$63;
                    }
                    else {
                    }
                  }
                  else {
                  }
                }
                inner$52 = this.context.indented(t$46);
                scrut$53 = inner$52.isEmpty();
                Object match$67 = scrut$53;
                if (MlsRuntime.same(match$67, false)) {
                  scrut$54 = this.extendsAt(inner$52, grammar$40, power$41);
                  Object match$68 = scrut$54;
                  if (MlsRuntime.same(match$68, true)) {
                    tmp$56 = this.context.join(inner$52, grammar$40, ((scala.collection.immutable.List) (at$45.tail())));
                    this.rest = tmp$56;
                  }
                  else {
                    more$43 = false;
                  }
                }
                else {
                  more$43 = false;
                }
              }
              continue lbl$44;
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      return acc$42;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$69 = null;
      hkmc2.syntax.Stroken scrut$70 = null;
      scrut$69 = this.rest.isEmpty();
      Object match$71 = scrut$69;
      if (MlsRuntime.same(match$71, false)) {
        scrut$70 = this.rest.head()._1();
        Object match$72 = scrut$70;
        if (match$72 instanceof hkmc2.syntax.NEWLINE$) {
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
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$73) {
      hkmc2.syntax.Stroken scrut$74 = null;
      hkmc2.syntax.Stroken t$75 = null;
      scala.Option tmp$76 = null;
      scala.Option tmp$77 = null;
      scrut$74 = this.rest.head()._1();
      Object match$78 = scrut$74;
      if (match$78 instanceof hkmc2.syntax.NEWLINE$) {
        t$75 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$76 = grammar$73.start(t$75);
        Object match$79 = tmp$76.isEmpty();
        if (MlsRuntime.same(match$79, true)) {
          tmp$77 = GrammarModule.Grammar.statement.start(t$75);
          return tmp$77.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$80, hkmc2.syntax.descent.Kind grammar$81, Integer power$82) {
      hkmc2.syntax.Stroken t$83 = null;
      scala.Option choice$84 = null;
      Boolean scrut$85 = null;
      Integer tmp$86 = null;
      t$83 = tokens$80.head()._1();
      choice$84 = grammar$81.next(t$83);
      scrut$85 = choice$84.isDefined();
      Object match$87 = scrut$85;
      if (MlsRuntime.same(match$87, true)) {
        tmp$86 = ((hkmc2.syntax.descent.Production) (choice$84.get())).leftPower(t$83);
        return (tmp$86 > power$82);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$88, scala.Option<hkmc2.syntax.Tree> lhs$89) {
      scala.Tuple2 head$90 = null;
      Boolean scrut$91 = null;
      hkmc2.syntax.descent.Parts parts$92 = null;
      Object i$93 = null;
      scala.collection.immutable.List tmp$94 = null;
      scala.collection.immutable.List tmp$95 = null;
      head$90 = this.take();
      scrut$91 = rule$88.inside().isDefined();
      Object match$96 = scrut$91;
      if (MlsRuntime.same(match$96, true)) {
        tmp$94 = this.context.contents(((hkmc2.syntax.Stroken) (head$90._1())));
        tmp$95 = this.items(tmp$94, rule$88.inside().get());
      }
      else {
        tmp$95 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$92 = new hkmc2.syntax.descent.Parts(head$90, lhs$89, tmp$95, rule$88.size());
      i$93 = 0;
      lbl$97: while (true) {
        Object scrut$98 = null;
        hkmc2.syntax.descent.Step step$99 = null;
        Integer p$100 = null;
        Boolean scrut$101 = null;
        Boolean scrut$102 = null;
        Boolean tmp$103 = null;
        hkmc2.syntax.Tree tmp$104 = null;
        Object tmp$105 = null;
        scrut$98 = (((Number) (i$93)).doubleValue() < rule$88.size());
        Object match$106 = scrut$98;
        if (MlsRuntime.same(match$106, true)) {
          step$99 = rule$88.step(((Integer) (i$93)));
          p$100 = rule$88.rightPower(((hkmc2.syntax.Stroken) (head$90._1())), step$99);
          scrut$101 = step$99.marker().isDefined();
          Object match$107 = scrut$101;
          if (MlsRuntime.same(match$107, true)) {
            MlsRuntime.discard(this.clause(step$99, head$90, p$100, parts$92, ((Integer) (i$93))));
          }
          else {
            scrut$102 = step$99.optional();
            Object match$108 = scrut$102;
            if (MlsRuntime.same(match$108, false)) {
              tmp$104 = this.operand(step$99.kind(), p$100, head$90);
              parts$92.put(((Integer) (i$93)), head$90, tmp$104);
            }
            else {
              tmp$103 = this.canStart(step$99.kind());
              Object match$109 = tmp$103;
              if (MlsRuntime.same(match$109, true)) {
                tmp$104 = this.operand(step$99.kind(), p$100, head$90);
                parts$92.put(((Integer) (i$93)), head$90, tmp$104);
              }
              else {
              }
            }
          }
          tmp$105 = MlsRuntime.add(i$93, 1);
          i$93 = tmp$105;
          continue lbl$97;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$88, parts$92);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$110) {
      Boolean scrut$111 = null;
      scala.Option tmp$112 = null;
      scrut$111 = this.boundary();
      Object match$113 = scrut$111;
      if (MlsRuntime.same(match$113, true)) {
        return false;
      }
      else {
        tmp$112 = grammar$110.start(this.rest.head()._1());
        return tmp$112.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$114, Integer power$115, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$116) {
      Boolean scrut$117 = null;
      Boolean scrut$118 = null;
      hkmc2.syntax.Stroken scrut$119 = null;
      Boolean scrut$120 = null;
      scala.Option tmp$121 = null;
      scrut$117 = this.rest.isEmpty();
      Object match$122 = scrut$117;
      if (MlsRuntime.same(match$122, false)) {
        scrut$119 = this.rest.head()._1();
        Object match$123 = scrut$119;
        if (match$123 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$121 = grammar$114.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$118 = tmp$121.isDefined();
          Object match$124 = scrut$118;
          if (MlsRuntime.same(match$124, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$120 = this.boundary();
      Object match$125 = scrut$120;
      if (MlsRuntime.same(match$125, true)) {
        return this.context.expected(grammar$114.name(), this.rest, after$116);
      }
      else {
        return this.parse(grammar$114, power$115);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$126, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$127, Integer power$128, hkmc2.syntax.descent.Parts parts$129, Integer i$130) {
      scala.collection.immutable.List at$131 = null;
      Boolean scrut$132 = null;
      scala.Tuple2 marker$133 = null;
      Boolean scrut$134 = null;
      Boolean scrut$135 = null;
      hkmc2.syntax.Tree tmp$136 = null;
      hkmc2.syntax.Tree tmp$137 = null;
      at$131 = this.aligned();
      scrut$132 = at$131.isEmpty();
      $03c3$0024x$138: {
        Object match$139 = scrut$132;
        if (MlsRuntime.same(match$139, false)) {
          scrut$134 = step$126.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$131.head()))._1())));
          Object match$140 = scrut$134;
          if (MlsRuntime.same(match$140, true)) {
            this.rest = at$131;
            marker$133 = this.take();
            tmp$137 = this.operand(step$126.kind(), power$128, marker$133);
            parts$129.put(i$130, marker$133, tmp$137);
            break $03c3$0024x$138;
          }
          else {
          }
        }
        scrut$135 = step$126.optional();
        Object match$141 = scrut$135;
        if (MlsRuntime.same(match$141, false)) {
          tmp$136 = this.context.missingClause(step$126.marker().get(), at$131, parts$129);
          parts$129.put(i$130, head$127, tmp$136);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$142) {
      return this.items(input$142, GrammarModule.Grammar.statement);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$143 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
