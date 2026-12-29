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
        Object scrut$50 = null;
        scala.collection.immutable.List inner$51 = null;
        Boolean scrut$52 = null;
        Boolean scrut$53 = null;
        Boolean scrut$54 = null;
        scala.collection.immutable.List tmp$55 = null;
        Integer tmp$56 = null;
        scala.Some tmp$57 = null;
        hkmc2.syntax.Tree tmp$58 = null;
        Object match$59 = more$43;
        if (MlsRuntime.same(match$59, true)) {
          scrut$54 = this.rest.isEmpty();
          Object match$60 = scrut$54;
          if (MlsRuntime.same(match$60, false)) {
            at$45 = this.aligned();
            t$46 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$45.head()))._1()));
            choice$47 = grammar$40.next(t$46);
            scrut$48 = choice$47.isDefined();
            $03c3$0024x$61: {
              Object match$62 = scrut$48;
              if (MlsRuntime.same(match$62, true)) {
                tmp$56 = ((hkmc2.syntax.descent.Production) (choice$47.get())).leftPower(t$46);
                scrut$50 = (tmp$56 > power$41);
                Object match$63 = scrut$50;
                if (MlsRuntime.same(match$63, true)) {
                  scrut$49 = this.continues(grammar$40);
                  Object match$64 = scrut$49;
                  if (MlsRuntime.same(match$64, true)) {
                    this.rest = at$45;
                    tmp$57 = new scala.Some(acc$42);
                    tmp$58 = this.read(((hkmc2.syntax.descent.Production) (choice$47.get())), tmp$57);
                    acc$42 = tmp$58;
                    break $03c3$0024x$61;
                  }
                  else {
                  }
                }
                else {
                }
              }
              inner$51 = this.context.indented(t$46);
              scrut$52 = inner$51.isEmpty();
              Object match$65 = scrut$52;
              if (MlsRuntime.same(match$65, false)) {
                scrut$53 = this.extendsAt(inner$51, grammar$40, power$41);
                Object match$66 = scrut$53;
                if (MlsRuntime.same(match$66, true)) {
                  tmp$55 = this.context.join(inner$51, grammar$40, ((scala.collection.immutable.List) (at$45.tail())));
                  this.rest = tmp$55;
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
      Boolean scrut$67 = null;
      hkmc2.syntax.Stroken scrut$68 = null;
      scrut$67 = this.rest.isEmpty();
      Object match$69 = scrut$67;
      if (MlsRuntime.same(match$69, false)) {
        scrut$68 = this.rest.head()._1();
        Object match$70 = scrut$68;
        if (match$70 instanceof hkmc2.syntax.NEWLINE$) {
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
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$71) {
      hkmc2.syntax.Stroken scrut$72 = null;
      hkmc2.syntax.Stroken t$73 = null;
      scala.Option tmp$74 = null;
      scala.Option tmp$75 = null;
      scrut$72 = this.rest.head()._1();
      Object match$76 = scrut$72;
      if (match$76 instanceof hkmc2.syntax.NEWLINE$) {
        t$73 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$74 = grammar$71.start(t$73);
        Object match$77 = tmp$74.isEmpty();
        if (MlsRuntime.same(match$77, true)) {
          tmp$75 = GrammarModule.Grammar.statement.start(t$73);
          return tmp$75.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$78, hkmc2.syntax.descent.Kind grammar$79, Integer power$80) {
      hkmc2.syntax.Stroken t$81 = null;
      scala.Option choice$82 = null;
      Boolean scrut$83 = null;
      Integer tmp$84 = null;
      t$81 = tokens$78.head()._1();
      choice$82 = grammar$79.next(t$81);
      scrut$83 = choice$82.isDefined();
      Object match$85 = scrut$83;
      if (MlsRuntime.same(match$85, true)) {
        tmp$84 = ((hkmc2.syntax.descent.Production) (choice$82.get())).leftPower(t$81);
        return (tmp$84 > power$80);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$86, scala.Option<hkmc2.syntax.Tree> lhs$87) {
      scala.Tuple2 head$88 = null;
      Boolean scrut$89 = null;
      hkmc2.syntax.descent.Parts parts$90 = null;
      Object i$91 = null;
      scala.collection.immutable.List tmp$92 = null;
      scala.collection.immutable.List tmp$93 = null;
      head$88 = this.take();
      scrut$89 = rule$86.inside().isDefined();
      Object match$94 = scrut$89;
      if (MlsRuntime.same(match$94, true)) {
        tmp$92 = this.context.contents(((hkmc2.syntax.Stroken) (head$88._1())));
        tmp$93 = this.items(tmp$92, rule$86.inside().get());
      }
      else {
        tmp$93 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$90 = new hkmc2.syntax.descent.Parts(head$88, lhs$87, tmp$93, rule$86.size());
      i$91 = 0;
      lbl$95: while (true) {
        Object scrut$96 = null;
        hkmc2.syntax.descent.Step step$97 = null;
        Integer p$98 = null;
        Boolean scrut$99 = null;
        Boolean scrut$100 = null;
        Boolean tmp$101 = null;
        hkmc2.syntax.Tree tmp$102 = null;
        Object tmp$103 = null;
        scrut$96 = (((Number) (i$91)).doubleValue() < rule$86.size());
        Object match$104 = scrut$96;
        if (MlsRuntime.same(match$104, true)) {
          step$97 = rule$86.step(((Integer) (i$91)));
          p$98 = rule$86.rightPower(((hkmc2.syntax.Stroken) (head$88._1())), step$97);
          scrut$99 = step$97.marker().isDefined();
          Object match$105 = scrut$99;
          if (MlsRuntime.same(match$105, true)) {
            MlsRuntime.discard(this.clause(step$97, head$88, p$98, parts$90, ((Integer) (i$91))));
          }
          else {
            scrut$100 = step$97.optional();
            Object match$106 = scrut$100;
            if (MlsRuntime.same(match$106, false)) {
              tmp$102 = this.operand(step$97.kind(), p$98, head$88);
              parts$90.put(((Integer) (i$91)), head$88, tmp$102);
            }
            else {
              tmp$101 = this.canStart(step$97.kind());
              Object match$107 = tmp$101;
              if (MlsRuntime.same(match$107, true)) {
                tmp$102 = this.operand(step$97.kind(), p$98, head$88);
                parts$90.put(((Integer) (i$91)), head$88, tmp$102);
              }
              else {
              }
            }
          }
          tmp$103 = MlsRuntime.add(i$91, 1);
          i$91 = tmp$103;
          continue lbl$95;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$86, parts$90);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$108) {
      Boolean scrut$109 = null;
      scala.Option tmp$110 = null;
      scrut$109 = this.boundary();
      Object match$111 = scrut$109;
      if (MlsRuntime.same(match$111, true)) {
        return false;
      }
      else {
        tmp$110 = grammar$108.start(this.rest.head()._1());
        return tmp$110.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$112, Integer power$113, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$114) {
      Boolean scrut$115 = null;
      Boolean scrut$116 = null;
      hkmc2.syntax.Stroken scrut$117 = null;
      Boolean scrut$118 = null;
      scala.Option tmp$119 = null;
      scrut$115 = this.rest.isEmpty();
      Object match$120 = scrut$115;
      if (MlsRuntime.same(match$120, false)) {
        scrut$117 = this.rest.head()._1();
        Object match$121 = scrut$117;
        if (match$121 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$119 = grammar$112.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$116 = tmp$119.isDefined();
          Object match$122 = scrut$116;
          if (MlsRuntime.same(match$122, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$118 = this.boundary();
      Object match$123 = scrut$118;
      if (MlsRuntime.same(match$123, true)) {
        return this.context.expected(grammar$112.name(), this.rest, after$114);
      }
      else {
        return this.parse(grammar$112, power$113);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$124, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$125, Integer power$126, hkmc2.syntax.descent.Parts parts$127, Integer i$128) {
      scala.collection.immutable.List at$129 = null;
      Boolean scrut$130 = null;
      scala.Tuple2 marker$131 = null;
      Boolean scrut$132 = null;
      Boolean scrut$133 = null;
      hkmc2.syntax.Tree tmp$134 = null;
      hkmc2.syntax.Tree tmp$135 = null;
      at$129 = this.aligned();
      scrut$130 = at$129.isEmpty();
      $03c3$0024x$136: {
        Object match$137 = scrut$130;
        if (MlsRuntime.same(match$137, false)) {
          scrut$132 = step$124.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$129.head()))._1())));
          Object match$138 = scrut$132;
          if (MlsRuntime.same(match$138, true)) {
            this.rest = at$129;
            marker$131 = this.take();
            tmp$135 = this.operand(step$124.kind(), power$126, marker$131);
            parts$127.put(i$128, marker$131, tmp$135);
            break $03c3$0024x$136;
          }
          else {
          }
        }
        scrut$133 = step$124.optional();
        Object match$139 = scrut$133;
        if (MlsRuntime.same(match$139, false)) {
          tmp$134 = this.context.missingClause(step$124.marker().get(), at$129, parts$127);
          parts$127.put(i$128, head$125, tmp$134);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$140) {
      return this.items(input$140, GrammarModule.Grammar.statement);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$141 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
