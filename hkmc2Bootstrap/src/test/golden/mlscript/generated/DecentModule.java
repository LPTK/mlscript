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
    private scala.collection.immutable.List<hkmc2.syntax.Tree> items(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$7, hkmc2.syntax.descent.Kind grammar$8, Boolean continuations$9) {
      scala.collection.immutable.List saved$10 = null;
      hkmc2.syntax.descent.Items trees$11 = null;
      saved$10 = this.rest;
      this.rest = input$7;
      trees$11 = this.context.items();
      lbl$12: while (true) {
        Boolean scrut$13 = null;
        Boolean scrut$14 = null;
        scala.Tuple2 sep$15 = null;
        hkmc2.syntax.Stroken scrut$16 = null;
        scala.collection.immutable.List inner$17 = null;
        Boolean scrut$18 = null;
        Boolean scrut$19 = null;
        Boolean scrut$20 = null;
        Boolean scrut$21 = null;
        Boolean scrut$22 = null;
        Object tmp$23 = null;
        scala.Option tmp$24 = null;
        hkmc2.syntax.Tree tmp$25 = null;
        scala.Option tmp$26 = null;
        hkmc2.syntax.Tree tmp$27 = null;
        hkmc2.syntax.Tree tmp$28 = null;
        scala.Tuple2 tmp$29 = null;
        hkmc2.syntax.Tree tmp$30 = null;
        hkmc2.syntax.Tree tmp$31 = null;
        scrut$13 = this.rest.isEmpty();
        Object match$32 = scrut$13;
        if (MlsRuntime.same(match$32, false)) {
          scrut$14 = this.boundary();
          Object match$33 = scrut$14;
          if (MlsRuntime.same(match$33, true)) {
            sep$15 = this.take();
            scrut$16 = ((hkmc2.syntax.Stroken) (sep$15._1()));
            Object match$34 = scrut$16;
            if (match$34 instanceof hkmc2.syntax.COMMA$) {
              scrut$19 = this.rest.isEmpty();
              Object match$35 = scrut$19;
              if (MlsRuntime.same(match$35, false)) {
                inner$17 = this.context.indented(this.rest.head()._1());
                scrut$18 = inner$17.isEmpty();
                Object match$36 = scrut$18;
                if (MlsRuntime.same(match$36, false)) {
                  tmp$23 = ((scala.collection.SeqOps) (inner$17)).appendedAll(((scala.collection.IterableOnce) (this.rest.tail())));
                  this.rest = ((scala.collection.immutable.List) (tmp$23));
                  continue lbl$12;
                }
                else {
                  continue lbl$12;
                }
              }
              else {
                continue lbl$12;
              }
            }
            else {
              continue lbl$12;
            }
          }
          else {
            Object match$37 = continuations$9;
            if (MlsRuntime.same(match$37, true)) {
              tmp$24 = GrammarModule.Grammar.interlude.start(this.rest.head()._1());
              scrut$20 = tmp$24.isDefined();
              Object match$38 = scrut$20;
              if (MlsRuntime.same(match$38, true)) {
                tmp$25 = this.parse(GrammarModule.Grammar.interlude, 0);
                trees$11.add(tmp$25);
              }
              else {
                tmp$26 = GrammarModule.Grammar.bare.next(this.rest.head()._1());
                scrut$21 = tmp$26.isDefined();
                Object match$39 = scrut$21;
                if (MlsRuntime.same(match$39, true)) {
                  tmp$27 = this.context.point();
                  tmp$28 = this.climb(tmp$27, grammar$8, 0);
                  trees$11.add(tmp$28);
                }
                else {
                  tmp$29 = this.take();
                  tmp$30 = this.context.expectedArm(tmp$29);
                  trees$11.add(tmp$30);
                }
              }
            }
            else {
              tmp$31 = this.parse(grammar$8, 0);
              trees$11.add(tmp$31);
            }
            scrut$22 = this.boundary();
            Object match$40 = scrut$22;
            if (MlsRuntime.same(match$40, false)) {
              this.context.separated(this.rest);
              lbl$41: while (true) {
                Boolean scrut$42 = null;
                scrut$42 = this.boundary();
                Object match$43 = scrut$42;
                if (MlsRuntime.same(match$43, false)) {
                  MlsRuntime.discard(this.take());
                  continue lbl$41;
                }
                else {
                }
                break;
              }
              continue lbl$12;
            }
            else {
              continue lbl$12;
            }
          }
        }
        else {
        }
        break;
      }
      this.rest = saved$10;
      return trees$11.result();
    }
    private hkmc2.syntax.Tree parse(hkmc2.syntax.descent.Kind grammar$44, Integer power$45) {
      scala.Option choice$46 = null;
      Boolean scrut$47 = null;
      hkmc2.syntax.Tree first$48 = null;
      Boolean scrut$49 = null;
      scala.Tuple2 tmp$50 = null;
      scala.Option tmp$51 = null;
      choice$46 = grammar$44.start(this.rest.head()._1());
      scrut$47 = choice$46.isEmpty();
      Object match$52 = scrut$47;
      if (MlsRuntime.same(match$52, true)) {
        tmp$50 = this.take();
        return this.context.unexpected(tmp$50);
      }
      else {
        tmp$51 = scala.Option.empty();
        first$48 = this.read(((hkmc2.syntax.descent.Production) (choice$46.get())), tmp$51);
        scrut$49 = ((hkmc2.syntax.descent.Production) (choice$46.get())).delimited();
        Object match$53 = scrut$49;
        if (MlsRuntime.same(match$53, true)) {
          return first$48;
        }
        else {
          return this.climb(first$48, grammar$44, power$45);
        }
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$54, hkmc2.syntax.descent.Kind grammar$55, Integer power$56) {
      hkmc2.syntax.Tree acc$57 = null;
      Boolean more$58 = null;
      acc$57 = first$54;
      more$58 = true;
      lbl$59: while (true) {
        scala.collection.immutable.List at$60 = null;
        hkmc2.syntax.Stroken t$61 = null;
        scala.collection.immutable.List group$62 = null;
        scala.Option choice$63 = null;
        Boolean scrut$64 = null;
        Boolean scrut$65 = null;
        Boolean scrut$66 = null;
        Boolean scrut$67 = null;
        Boolean scrut$68 = null;
        scala.collection.immutable.List lines$69 = null;
        Object scrut$70 = null;
        scala.collection.immutable.List arms$71 = null;
        Boolean scrut$72 = null;
        Boolean scrut$73 = null;
        Boolean scrut$74 = null;
        Object scrut$75 = null;
        scala.collection.immutable.List inner$76 = null;
        Boolean scrut$77 = null;
        Boolean scrut$78 = null;
        Boolean scrut$79 = null;
        scala.collection.immutable.List tmp$80 = null;
        Boolean tmp$81 = null;
        hkmc2.syntax.Tree tmp$82 = null;
        Integer tmp$83 = null;
        hkmc2.syntax.Tree tmp$84 = null;
        Object tmp$85 = null;
        scala.collection.immutable.List tmp$86 = null;
        Integer tmp$87 = null;
        scala.Some tmp$88 = null;
        hkmc2.syntax.Tree tmp$89 = null;
        Object match$90 = more$58;
        if (MlsRuntime.same(match$90, true)) {
          scrut$79 = this.rest.isEmpty();
          Object match$91 = scrut$79;
          if (MlsRuntime.same(match$91, false)) {
            at$60 = this.aligned();
            t$61 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$60.head()))._1()));
            group$62 = this.context.continuation(t$61, GrammarModule.Grammar.bare);
            choice$63 = grammar$55.next(t$61);
            scrut$64 = grammar$55.follows(acc$57, ((scala.Tuple2) (at$60.head())));
            Object match$92 = scrut$64;
            if (MlsRuntime.same(match$92, false)) {
              more$58 = false;
              continue lbl$59;
            }
            else {
              scrut$65 = group$62.isEmpty();
              Object match$93 = scrut$65;
              if (MlsRuntime.same(match$93, false)) {
                scrut$66 = this.extendsAt(group$62, grammar$55, power$56);
                Object match$94 = scrut$66;
                if (MlsRuntime.same(match$94, true)) {
                  scrut$72 = this.continues(grammar$55);
                  Object match$95 = scrut$72;
                  if (MlsRuntime.same(match$95, true)) {
                    tmp$80 = this.context.indented(t$61);
                    scrut$67 = tmp$80.isEmpty();
                    Object match$96 = scrut$67;
                    if (MlsRuntime.same(match$96, false)) {
                      tmp$81 = true;
                    }
                    else {
                      tmp$81 = false;
                    }
                    $03c3$0024x$97: {
                      Object match$98 = tmp$81;
                      if (MlsRuntime.same(match$98, true)) {
                        scrut$68 = this.context.multiple(group$62);
                        Object match$99 = scrut$68;
                        if (MlsRuntime.same(match$99, false)) {
                          tmp$85 = ((scala.collection.SeqOps) (group$62)).appendedAll(((scala.collection.IterableOnce) (at$60.tail())));
                          this.rest = ((scala.collection.immutable.List) (tmp$85));
                          break $03c3$0024x$97;
                        }
                        else {
                        }
                      }
                      this.rest = ((scala.collection.immutable.List) (at$60.tail()));
                      lines$69 = this.context.separateLines(group$62);
                      scrut$70 = MlsRuntime.same(grammar$55, GrammarModule.Grammar.branch);
                      Object match$100 = scrut$70;
                      if (MlsRuntime.same(match$100, true)) {
                        arms$71 = this.items(lines$69, grammar$55, true);
                        tmp$82 = this.context.split(acc$57, arms$71);
                        acc$57 = tmp$82;
                      }
                      else {
                        Object match$101 = tmp$81;
                        if (MlsRuntime.same(match$101, true)) {
                          tmp$83 = power$56;
                        }
                        else {
                          tmp$83 = 0;
                        }
                        tmp$84 = this.chain(acc$57, lines$69, grammar$55, tmp$83);
                        acc$57 = tmp$84;
                      }
                    }
                    continue lbl$59;
                  }
                  else {
                    more$58 = false;
                    continue lbl$59;
                  }
                }
                else {
                  more$58 = false;
                  continue lbl$59;
                }
              }
              else {
                scrut$73 = choice$63.isDefined();
                $03c3$0024x$102: {
                  Object match$103 = scrut$73;
                  if (MlsRuntime.same(match$103, true)) {
                    tmp$87 = ((hkmc2.syntax.descent.Production) (choice$63.get())).leftPower(t$61);
                    scrut$75 = (tmp$87 > power$56);
                    Object match$104 = scrut$75;
                    if (MlsRuntime.same(match$104, true)) {
                      scrut$74 = this.continues(grammar$55);
                      Object match$105 = scrut$74;
                      if (MlsRuntime.same(match$105, true)) {
                        this.rest = at$60;
                        tmp$88 = new scala.Some(acc$57);
                        tmp$89 = this.read(((hkmc2.syntax.descent.Production) (choice$63.get())), tmp$88);
                        acc$57 = tmp$89;
                        break $03c3$0024x$102;
                      }
                      else {
                      }
                    }
                    else {
                    }
                  }
                  inner$76 = this.context.indented(t$61);
                  scrut$77 = inner$76.isEmpty();
                  Object match$106 = scrut$77;
                  if (MlsRuntime.same(match$106, false)) {
                    scrut$78 = this.extendsAt(inner$76, grammar$55, power$56);
                    Object match$107 = scrut$78;
                    if (MlsRuntime.same(match$107, true)) {
                      tmp$86 = this.context.join(inner$76, grammar$55, ((scala.collection.immutable.List) (at$60.tail())));
                      this.rest = tmp$86;
                    }
                    else {
                      more$58 = false;
                    }
                  }
                  else {
                    more$58 = false;
                  }
                }
                continue lbl$59;
              }
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      return acc$57;
    }
    private hkmc2.syntax.Tree chain(hkmc2.syntax.Tree first$108, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> lines$109, hkmc2.syntax.descent.Kind grammar$110, Integer power$111) {
      scala.collection.immutable.List saved$112 = null;
      hkmc2.syntax.Tree acc$113 = null;
      Boolean more$114 = null;
      Object tmp$115 = null;
      saved$112 = this.rest;
      this.rest = lines$109;
      acc$113 = first$108;
      more$114 = true;
      lbl$116: while (true) {
        Boolean scrut$117 = null;
        scala.Tuple2 at$118 = null;
        scala.Option choice$119 = null;
        Boolean scrut$120 = null;
        Boolean scrut$121 = null;
        Object scrut$122 = null;
        hkmc2.syntax.Tree next$123 = null;
        Boolean scrut$124 = null;
        Boolean scrut$125 = null;
        Boolean tmp$126 = null;
        Boolean tmp$127 = null;
        scala.Option tmp$128 = null;
        scala.Tuple2 tmp$129 = null;
        scala.Tuple2 tmp$130 = null;
        Integer tmp$131 = null;
        scala.Some tmp$132 = null;
        hkmc2.syntax.Tree tmp$133 = null;
        scala.Tuple2 tmp$134 = null;
        Object match$135 = more$114;
        if (MlsRuntime.same(match$135, true)) {
          scrut$125 = this.rest.isEmpty();
          Object match$136 = scrut$125;
          if (MlsRuntime.same(match$136, false)) {
            scrut$117 = this.boundary();
            Object match$137 = scrut$117;
            if (MlsRuntime.same(match$137, true)) {
              MlsRuntime.discard(this.take());
              continue lbl$116;
            }
            else {
              at$118 = this.rest.head();
              choice$119 = grammar$110.next(((hkmc2.syntax.Stroken) (at$118._1())));
              Object match$138 = choice$119.isEmpty();
              if (MlsRuntime.same(match$138, false)) {
                scrut$120 = grammar$110.follows(acc$113, at$118);
                Object match$139 = scrut$120;
                if (MlsRuntime.same(match$139, false)) {
                  tmp$127 = true;
                }
                else {
                  tmp$127 = false;
                }
                tmp$126 = tmp$127;
              }
              else {
                tmp$126 = true;
              }
              Object match$140 = tmp$126;
              if (MlsRuntime.same(match$140, true)) {
                tmp$128 = GrammarModule.Grammar.branch.next(((hkmc2.syntax.Stroken) (at$118._1())));
                scrut$121 = tmp$128.isDefined();
                Object match$141 = scrut$121;
                if (MlsRuntime.same(match$141, true)) {
                  tmp$129 = this.take();
                  this.context.weakerArm(tmp$129);
                }
                else {
                  tmp$130 = this.take();
                  this.context.expectedArm(tmp$130);
                }
                lbl$142: while (true) {
                  Boolean scrut$143 = null;
                  scrut$143 = this.boundary();
                  Object match$144 = scrut$143;
                  if (MlsRuntime.same(match$144, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$142;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$116;
              }
              else {
                tmp$131 = ((hkmc2.syntax.descent.Production) (choice$119.get())).leftPower(((hkmc2.syntax.Stroken) (at$118._1())));
                scrut$122 = (tmp$131 > power$111);
                Object match$145 = scrut$122;
                if (MlsRuntime.same(match$145, true)) {
                  tmp$132 = new scala.Some(acc$113);
                  next$123 = this.read(((hkmc2.syntax.descent.Production) (choice$119.get())), tmp$132);
                  tmp$133 = this.climb(next$123, grammar$110, power$111);
                  acc$113 = tmp$133;
                  continue lbl$116;
                }
                else {
                  scrut$124 = this.context.multiple(this.rest);
                  Object match$146 = scrut$124;
                  if (MlsRuntime.same(match$146, true)) {
                    tmp$134 = this.take();
                    this.context.weakerArm(tmp$134);
                    lbl$147: while (true) {
                      Boolean scrut$148 = null;
                      scrut$148 = this.boundary();
                      Object match$149 = scrut$148;
                      if (MlsRuntime.same(match$149, false)) {
                        MlsRuntime.discard(this.take());
                        continue lbl$147;
                      }
                      else {
                      }
                      break;
                    }
                    continue lbl$116;
                  }
                  else {
                    more$114 = false;
                    continue lbl$116;
                  }
                }
              }
            }
          }
          else {
          }
        }
        else {
        }
        break;
      }
      tmp$115 = ((scala.collection.SeqOps) (this.rest)).appendedAll(saved$112);
      this.rest = ((scala.collection.immutable.List) (tmp$115));
      return acc$113;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$150 = null;
      hkmc2.syntax.Stroken scrut$151 = null;
      scrut$150 = this.rest.isEmpty();
      Object match$152 = scrut$150;
      if (MlsRuntime.same(match$152, false)) {
        scrut$151 = this.rest.head()._1();
        Object match$153 = scrut$151;
        if (match$153 instanceof hkmc2.syntax.NEWLINE$) {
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
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$154) {
      hkmc2.syntax.Stroken scrut$155 = null;
      hkmc2.syntax.Stroken t$156 = null;
      scala.Option tmp$157 = null;
      scala.Option tmp$158 = null;
      scrut$155 = this.rest.head()._1();
      Object match$159 = scrut$155;
      if (match$159 instanceof hkmc2.syntax.NEWLINE$) {
        t$156 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$157 = grammar$154.start(t$156);
        Object match$160 = tmp$157.isEmpty();
        if (MlsRuntime.same(match$160, true)) {
          tmp$158 = GrammarModule.Grammar.statement.start(t$156);
          return tmp$158.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$161, hkmc2.syntax.descent.Kind grammar$162, Integer power$163) {
      hkmc2.syntax.Stroken t$164 = null;
      scala.Option choice$165 = null;
      Boolean scrut$166 = null;
      Integer tmp$167 = null;
      t$164 = tokens$161.head()._1();
      choice$165 = grammar$162.next(t$164);
      scrut$166 = choice$165.isDefined();
      Object match$168 = scrut$166;
      if (MlsRuntime.same(match$168, true)) {
        tmp$167 = ((hkmc2.syntax.descent.Production) (choice$165.get())).leftPower(t$164);
        return (tmp$167 > power$163);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$169, scala.Option<hkmc2.syntax.Tree> lhs$170) {
      scala.Tuple2 head$171 = null;
      Boolean scrut$172 = null;
      hkmc2.syntax.descent.Parts parts$173 = null;
      Object i$174 = null;
      scala.collection.immutable.List tmp$175 = null;
      scala.collection.immutable.List tmp$176 = null;
      head$171 = this.take();
      scrut$172 = rule$169.inside().isDefined();
      Object match$177 = scrut$172;
      if (MlsRuntime.same(match$177, true)) {
        tmp$175 = this.context.contents(((hkmc2.syntax.Stroken) (head$171._1())));
        tmp$176 = this.items(tmp$175, rule$169.inside().get(), false);
      }
      else {
        tmp$176 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$173 = new hkmc2.syntax.descent.Parts(head$171, lhs$170, tmp$176, rule$169.size());
      i$174 = 0;
      lbl$178: while (true) {
        Object scrut$179 = null;
        hkmc2.syntax.descent.Step step$180 = null;
        Integer p$181 = null;
        Boolean scrut$182 = null;
        Boolean scrut$183 = null;
        Boolean tmp$184 = null;
        hkmc2.syntax.Tree tmp$185 = null;
        Object tmp$186 = null;
        scrut$179 = (((Number) (i$174)).doubleValue() < rule$169.size());
        Object match$187 = scrut$179;
        if (MlsRuntime.same(match$187, true)) {
          step$180 = rule$169.step(((Integer) (i$174)));
          p$181 = rule$169.rightPower(((hkmc2.syntax.Stroken) (head$171._1())), step$180);
          scrut$182 = step$180.marker().isDefined();
          Object match$188 = scrut$182;
          if (MlsRuntime.same(match$188, true)) {
            MlsRuntime.discard(this.clause(step$180, head$171, p$181, parts$173, ((Integer) (i$174))));
          }
          else {
            scrut$183 = step$180.optional();
            Object match$189 = scrut$183;
            if (MlsRuntime.same(match$189, false)) {
              tmp$185 = this.operand(step$180.kind(), p$181, head$171);
              parts$173.put(((Integer) (i$174)), head$171, tmp$185);
            }
            else {
              tmp$184 = this.canStart(step$180.kind());
              Object match$190 = tmp$184;
              if (MlsRuntime.same(match$190, true)) {
                tmp$185 = this.operand(step$180.kind(), p$181, head$171);
                parts$173.put(((Integer) (i$174)), head$171, tmp$185);
              }
              else {
              }
            }
          }
          tmp$186 = MlsRuntime.add(i$174, 1);
          i$174 = tmp$186;
          continue lbl$178;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$169, parts$173);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$191) {
      Boolean scrut$192 = null;
      scala.Option tmp$193 = null;
      scrut$192 = this.boundary();
      Object match$194 = scrut$192;
      if (MlsRuntime.same(match$194, true)) {
        return false;
      }
      else {
        tmp$193 = grammar$191.start(this.rest.head()._1());
        return tmp$193.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$195, Integer power$196, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$197) {
      Boolean scrut$198 = null;
      Boolean scrut$199 = null;
      hkmc2.syntax.Stroken scrut$200 = null;
      Boolean scrut$201 = null;
      scala.Option tmp$202 = null;
      scrut$198 = this.rest.isEmpty();
      Object match$203 = scrut$198;
      if (MlsRuntime.same(match$203, false)) {
        scrut$200 = this.rest.head()._1();
        Object match$204 = scrut$200;
        if (match$204 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$202 = grammar$195.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$199 = tmp$202.isDefined();
          Object match$205 = scrut$199;
          if (MlsRuntime.same(match$205, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$201 = this.boundary();
      Object match$206 = scrut$201;
      if (MlsRuntime.same(match$206, true)) {
        return this.context.expected(grammar$195.name(), this.rest, after$197);
      }
      else {
        return this.parse(grammar$195, power$196);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$207, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$208, Integer power$209, hkmc2.syntax.descent.Parts parts$210, Integer i$211) {
      scala.collection.immutable.List at$212 = null;
      Boolean scrut$213 = null;
      scala.Tuple2 marker$214 = null;
      Boolean scrut$215 = null;
      Boolean scrut$216 = null;
      hkmc2.syntax.Tree tmp$217 = null;
      hkmc2.syntax.Tree tmp$218 = null;
      at$212 = this.aligned();
      scrut$213 = at$212.isEmpty();
      $03c3$0024x$219: {
        Object match$220 = scrut$213;
        if (MlsRuntime.same(match$220, false)) {
          scrut$215 = step$207.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$212.head()))._1())));
          Object match$221 = scrut$215;
          if (MlsRuntime.same(match$221, true)) {
            this.rest = at$212;
            marker$214 = this.take();
            tmp$218 = this.operand(step$207.kind(), power$209, marker$214);
            parts$210.put(i$211, marker$214, tmp$218);
            break $03c3$0024x$219;
          }
          else {
          }
        }
        scrut$216 = step$207.optional();
        Object match$222 = scrut$216;
        if (MlsRuntime.same(match$222, false)) {
          tmp$217 = this.context.missingClause(step$207.marker().get(), at$212, parts$210);
          parts$210.put(i$211, head$208, tmp$217);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$223) {
      return this.items(input$223, GrammarModule.Grammar.statement, false);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$224 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
