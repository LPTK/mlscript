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
    private Boolean unwrapSiblings() {
      scala.collection.immutable.List inner$7 = null;
      Boolean scrut$8 = null;
      Object tmp$9 = null;
      inner$7 = this.context.indented(this.rest.head()._1());
      scrut$8 = inner$7.isEmpty();
      Object match$10 = scrut$8;
      if (MlsRuntime.same(match$10, true)) {
        return false;
      }
      else {
        tmp$9 = ((scala.collection.SeqOps) (inner$7)).appendedAll(((scala.collection.IterableOnce) (this.rest.tail())));
        this.rest = ((scala.collection.immutable.List) (tmp$9));
        return true;
      }
    }
    private scala.collection.immutable.List<hkmc2.syntax.Tree> items(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$11, hkmc2.syntax.descent.Kind grammar$12, Boolean continuations$13, Boolean grouped$14, Integer armPower$15) {
      scala.collection.immutable.List saved$16 = null;
      hkmc2.syntax.descent.Items trees$17 = null;
      saved$16 = this.rest;
      this.rest = input$11;
      trees$17 = this.context.items();
      lbl$18: while (true) {
        Boolean scrut$19 = null;
        Boolean scrut$20 = null;
        scala.Tuple2 sep$21 = null;
        hkmc2.syntax.Stroken scrut$22 = null;
        Boolean scrut$23 = null;
        Boolean scrut$24 = null;
        hkmc2.syntax.Tree tmp$25 = null;
        hkmc2.syntax.Tree tmp$26 = null;
        Boolean tmp$27 = null;
        scrut$19 = this.rest.isEmpty();
        Object match$28 = scrut$19;
        if (MlsRuntime.same(match$28, false)) {
          scrut$20 = this.boundary();
          Object match$29 = scrut$20;
          if (MlsRuntime.same(match$29, true)) {
            sep$21 = this.take();
            scrut$22 = ((hkmc2.syntax.Stroken) (sep$21._1()));
            Object match$30 = scrut$22;
            if (match$30 instanceof hkmc2.syntax.COMMA$) {
              scrut$23 = this.rest.isEmpty();
              Object match$31 = scrut$23;
              if (MlsRuntime.same(match$31, false)) {
                MlsRuntime.discard(this.unwrapSiblings());
                continue lbl$18;
              }
              else {
                continue lbl$18;
              }
            }
            else {
              continue lbl$18;
            }
          }
          else {
            Object match$32 = continuations$13;
            if (MlsRuntime.same(match$32, true)) {
              tmp$25 = this.arm(armPower$15);
              trees$17.add(tmp$25);
            }
            else {
              tmp$26 = this.parse(grammar$12, 0);
              trees$17.add(tmp$26);
            }
            scrut$24 = this.boundary();
            Object match$33 = scrut$24;
            if (MlsRuntime.same(match$33, false)) {
              Object match$34 = grouped$14;
              if (MlsRuntime.same(match$34, true)) {
                tmp$27 = this.unwrapSiblings();
                Object match$35 = tmp$27;
                if (MlsRuntime.same(match$35, false)) {
                  this.context.separated(this.rest);
                  lbl$36: while (true) {
                    Boolean scrut$37 = null;
                    scrut$37 = this.boundary();
                    Object match$38 = scrut$37;
                    if (MlsRuntime.same(match$38, false)) {
                      MlsRuntime.discard(this.take());
                      continue lbl$36;
                    }
                    else {
                    }
                    break;
                  }
                  continue lbl$18;
                }
                else {
                  continue lbl$18;
                }
              }
              else {
                this.context.separated(this.rest);
                lbl$39: while (true) {
                  Boolean scrut$40 = null;
                  scrut$40 = this.boundary();
                  Object match$41 = scrut$40;
                  if (MlsRuntime.same(match$41, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$39;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$18;
              }
            }
            else {
              continue lbl$18;
            }
          }
        }
        else {
        }
        break;
      }
      this.rest = saved$16;
      return trees$17.result();
    }
    private hkmc2.syntax.Tree arm(Integer power$42) {
      Boolean scrut$43 = null;
      Boolean scrut$44 = null;
      hkmc2.syntax.Tree point$45 = null;
      Boolean scrut$46 = null;
      hkmc2.syntax.Tree err$47 = null;
      scala.Option tmp$48 = null;
      scala.Option tmp$49 = null;
      scala.Tuple2 tmp$50 = null;
      scala.Tuple2 tmp$51 = null;
      tmp$48 = GrammarModule.Grammar.interlude.start(this.rest.head()._1());
      scrut$43 = tmp$48.isDefined();
      Object match$52 = scrut$43;
      if (MlsRuntime.same(match$52, true)) {
        return this.parse(GrammarModule.Grammar.interlude, 0);
      }
      else {
        tmp$49 = GrammarModule.Grammar.bare.next(this.rest.head()._1());
        scrut$44 = tmp$49.isEmpty();
        Object match$53 = scrut$44;
        if (MlsRuntime.same(match$53, true)) {
          tmp$50 = this.take();
          return this.context.expectedArm(tmp$50);
        }
        else {
          point$45 = this.context.point();
          scrut$46 = this.extendsAt(point$45, this.rest, GrammarModule.Grammar.branch, power$42);
          Object match$54 = scrut$46;
          if (MlsRuntime.same(match$54, true)) {
            return this.climb(point$45, GrammarModule.Grammar.branch, 0);
          }
          else {
            tmp$51 = this.take();
            err$47 = this.context.weakerArm(tmp$51);
            lbl$55: while (true) {
              Boolean scrut$56 = null;
              scrut$56 = this.boundary();
              Object match$57 = scrut$56;
              if (MlsRuntime.same(match$57, false)) {
                MlsRuntime.discard(this.take());
                continue lbl$55;
              }
              else {
              }
              break;
            }
            return err$47;
          }
        }
      }
    }
    private hkmc2.syntax.Tree parse(hkmc2.syntax.descent.Kind grammar$58, Integer power$59) {
      scala.Option choice$60 = null;
      Boolean scrut$61 = null;
      hkmc2.syntax.Tree first$62 = null;
      scala.Tuple2 tmp$63 = null;
      hkmc2.syntax.descent.Kind tmp$64 = null;
      choice$60 = grammar$58.start(this.rest.head()._1());
      scrut$61 = choice$60.isEmpty();
      Object match$65 = scrut$61;
      if (MlsRuntime.same(match$65, true)) {
        tmp$63 = this.take();
        return this.context.unexpected(tmp$63);
      }
      else {
        first$62 = this.read(((hkmc2.syntax.descent.Production) (choice$60.get())), scala.Option.empty());
        tmp$64 = ((hkmc2.syntax.descent.Production) (choice$60.get())).after(grammar$58);
        return this.climb(first$62, tmp$64, power$59);
      }
    }
    private hkmc2.syntax.Tree climb(hkmc2.syntax.Tree first$66, hkmc2.syntax.descent.Kind grammar$67, Integer power$68) {
      hkmc2.syntax.Tree acc$69 = null;
      Boolean more$70 = null;
      acc$69 = first$66;
      more$70 = true;
      lbl$71: while (true) {
        scala.collection.immutable.List at$72 = null;
        hkmc2.syntax.Stroken t$73 = null;
        scala.collection.immutable.List group$74 = null;
        scala.Option choice$75 = null;
        Boolean scrut$76 = null;
        Boolean scrut$77 = null;
        Boolean scrut$78 = null;
        Boolean scrut$79 = null;
        Boolean scrut$80 = null;
        scala.collection.immutable.List lines$81 = null;
        scala.collection.immutable.List arms$82 = null;
        Boolean scrut$83 = null;
        Boolean scrut$84 = null;
        Boolean scrut$85 = null;
        Object scrut$86 = null;
        scala.collection.immutable.List inner$87 = null;
        Boolean scrut$88 = null;
        Boolean scrut$89 = null;
        Boolean scrut$90 = null;
        scala.collection.immutable.List tmp$91 = null;
        Boolean tmp$92 = null;
        Boolean tmp$93 = null;
        Boolean tmp$94 = null;
        hkmc2.syntax.Tree tmp$95 = null;
        Integer tmp$96 = null;
        hkmc2.syntax.Tree tmp$97 = null;
        Object tmp$98 = null;
        scala.collection.immutable.List tmp$99 = null;
        Integer tmp$100 = null;
        scala.Some tmp$101 = null;
        hkmc2.syntax.Tree tmp$102 = null;
        Object match$103 = more$70;
        if (MlsRuntime.same(match$103, true)) {
          scrut$90 = this.rest.isEmpty();
          Object match$104 = scrut$90;
          if (MlsRuntime.same(match$104, false)) {
            at$72 = this.aligned();
            t$73 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$72.head()))._1()));
            group$74 = this.context.continuation(t$73, GrammarModule.Grammar.bare);
            choice$75 = grammar$67.nextAfter(acc$69, at$72);
            scrut$76 = grammar$67.follows(acc$69, ((scala.Tuple2) (at$72.head())));
            Object match$105 = scrut$76;
            if (MlsRuntime.same(match$105, false)) {
              more$70 = false;
              continue lbl$71;
            }
            else {
              scrut$77 = group$74.isEmpty();
              Object match$106 = scrut$77;
              if (MlsRuntime.same(match$106, false)) {
                scrut$78 = this.extendsAt(acc$69, group$74, grammar$67, power$68);
                Object match$107 = scrut$78;
                if (MlsRuntime.same(match$107, true)) {
                  scrut$83 = this.continues(grammar$67);
                  Object match$108 = scrut$83;
                  if (MlsRuntime.same(match$108, true)) {
                    tmp$91 = this.context.indented(t$73);
                    scrut$79 = tmp$91.isEmpty();
                    Object match$109 = scrut$79;
                    if (MlsRuntime.same(match$109, false)) {
                      tmp$92 = true;
                    }
                    else {
                      tmp$92 = false;
                    }
                    $03c3$0024x$110: {
                      Object match$111 = tmp$92;
                      if (MlsRuntime.same(match$111, true)) {
                        scrut$80 = this.context.multiple(group$74);
                        Object match$112 = scrut$80;
                        if (MlsRuntime.same(match$112, false)) {
                          tmp$98 = ((scala.collection.SeqOps) (group$74)).appendedAll(((scala.collection.IterableOnce) (at$72.tail())));
                          this.rest = ((scala.collection.immutable.List) (tmp$98));
                          break $03c3$0024x$110;
                        }
                        else {
                        }
                      }
                      this.rest = ((scala.collection.immutable.List) (at$72.tail()));
                      lines$81 = this.context.separateLines(group$74);
                      tmp$93 = MlsRuntime.same(grammar$67, GrammarModule.Grammar.branch);
                      Object match$113 = tmp$93;
                      if (MlsRuntime.same(match$113, false)) {
                        tmp$94 = MlsRuntime.same(grammar$67, GrammarModule.Grammar.testOperand);
                        Object match$114 = tmp$94;
                        if (MlsRuntime.same(match$114, true)) {
                          arms$82 = this.items(lines$81, GrammarModule.Grammar.branch, true, false, power$68);
                          tmp$95 = this.context.split(acc$69, arms$82);
                          acc$69 = tmp$95;
                        }
                        else {
                          Object match$115 = tmp$92;
                          if (MlsRuntime.same(match$115, true)) {
                            tmp$96 = power$68;
                          }
                          else {
                            tmp$96 = 0;
                          }
                          tmp$97 = this.chain(acc$69, lines$81, grammar$67, tmp$96);
                          acc$69 = tmp$97;
                        }
                      }
                      else {
                        arms$82 = this.items(lines$81, GrammarModule.Grammar.branch, true, false, power$68);
                        tmp$95 = this.context.split(acc$69, arms$82);
                        acc$69 = tmp$95;
                      }
                    }
                    continue lbl$71;
                  }
                  else {
                    more$70 = false;
                    continue lbl$71;
                  }
                }
                else {
                  more$70 = false;
                  continue lbl$71;
                }
              }
              else {
                scrut$84 = choice$75.isDefined();
                $03c3$0024x$116: {
                  Object match$117 = scrut$84;
                  if (MlsRuntime.same(match$117, true)) {
                    tmp$100 = ((hkmc2.syntax.descent.Production) (choice$75.get())).leftPower(t$73);
                    scrut$86 = (tmp$100 > power$68);
                    Object match$118 = scrut$86;
                    if (MlsRuntime.same(match$118, true)) {
                      scrut$85 = this.continues(grammar$67);
                      Object match$119 = scrut$85;
                      if (MlsRuntime.same(match$119, true)) {
                        this.rest = at$72;
                        tmp$101 = new scala.Some(acc$69);
                        tmp$102 = this.read(((hkmc2.syntax.descent.Production) (choice$75.get())), tmp$101);
                        acc$69 = tmp$102;
                        break $03c3$0024x$116;
                      }
                      else {
                      }
                    }
                    else {
                    }
                  }
                  inner$87 = this.context.indented(t$73);
                  scrut$88 = inner$87.isEmpty();
                  Object match$120 = scrut$88;
                  if (MlsRuntime.same(match$120, false)) {
                    scrut$89 = this.extendsAt(acc$69, inner$87, grammar$67, power$68);
                    Object match$121 = scrut$89;
                    if (MlsRuntime.same(match$121, true)) {
                      tmp$99 = this.context.join(inner$87, grammar$67, ((scala.collection.immutable.List) (at$72.tail())));
                      this.rest = tmp$99;
                    }
                    else {
                      more$70 = false;
                    }
                  }
                  else {
                    more$70 = false;
                  }
                }
                continue lbl$71;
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
      return acc$69;
    }
    private hkmc2.syntax.Tree chain(hkmc2.syntax.Tree first$122, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> lines$123, hkmc2.syntax.descent.Kind grammar$124, Integer power$125) {
      scala.collection.immutable.List saved$126 = null;
      hkmc2.syntax.Tree acc$127 = null;
      Boolean more$128 = null;
      Object tmp$129 = null;
      saved$126 = this.rest;
      this.rest = lines$123;
      acc$127 = first$122;
      more$128 = true;
      lbl$130: while (true) {
        Boolean scrut$131 = null;
        scala.Tuple2 at$132 = null;
        scala.Option choice$133 = null;
        Boolean scrut$134 = null;
        Boolean scrut$135 = null;
        Object scrut$136 = null;
        hkmc2.syntax.Tree next$137 = null;
        Boolean scrut$138 = null;
        Boolean scrut$139 = null;
        Boolean tmp$140 = null;
        Boolean tmp$141 = null;
        scala.Option tmp$142 = null;
        scala.Tuple2 tmp$143 = null;
        scala.Tuple2 tmp$144 = null;
        Integer tmp$145 = null;
        scala.Some tmp$146 = null;
        hkmc2.syntax.Tree tmp$147 = null;
        scala.Tuple2 tmp$148 = null;
        Object match$149 = more$128;
        if (MlsRuntime.same(match$149, true)) {
          scrut$139 = this.rest.isEmpty();
          Object match$150 = scrut$139;
          if (MlsRuntime.same(match$150, false)) {
            scrut$131 = this.boundary();
            Object match$151 = scrut$131;
            if (MlsRuntime.same(match$151, true)) {
              MlsRuntime.discard(this.take());
              continue lbl$130;
            }
            else {
              at$132 = this.rest.head();
              choice$133 = grammar$124.nextAfter(acc$127, this.rest);
              Object match$152 = choice$133.isEmpty();
              if (MlsRuntime.same(match$152, false)) {
                scrut$134 = grammar$124.follows(acc$127, at$132);
                Object match$153 = scrut$134;
                if (MlsRuntime.same(match$153, false)) {
                  tmp$141 = true;
                }
                else {
                  tmp$141 = false;
                }
                tmp$140 = tmp$141;
              }
              else {
                tmp$140 = true;
              }
              Object match$154 = tmp$140;
              if (MlsRuntime.same(match$154, true)) {
                tmp$142 = GrammarModule.Grammar.branch.next(((hkmc2.syntax.Stroken) (at$132._1())));
                scrut$135 = tmp$142.isDefined();
                Object match$155 = scrut$135;
                if (MlsRuntime.same(match$155, true)) {
                  tmp$143 = this.take();
                  this.context.weakerArm(tmp$143);
                }
                else {
                  tmp$144 = this.take();
                  this.context.expectedArm(tmp$144);
                }
                lbl$156: while (true) {
                  Boolean scrut$157 = null;
                  scrut$157 = this.boundary();
                  Object match$158 = scrut$157;
                  if (MlsRuntime.same(match$158, false)) {
                    MlsRuntime.discard(this.take());
                    continue lbl$156;
                  }
                  else {
                  }
                  break;
                }
                continue lbl$130;
              }
              else {
                tmp$145 = ((hkmc2.syntax.descent.Production) (choice$133.get())).leftPower(((hkmc2.syntax.Stroken) (at$132._1())));
                scrut$136 = (tmp$145 > power$125);
                Object match$159 = scrut$136;
                if (MlsRuntime.same(match$159, true)) {
                  tmp$146 = new scala.Some(acc$127);
                  next$137 = this.read(((hkmc2.syntax.descent.Production) (choice$133.get())), tmp$146);
                  tmp$147 = this.climb(next$137, grammar$124, power$125);
                  acc$127 = tmp$147;
                  continue lbl$130;
                }
                else {
                  scrut$138 = this.context.multiple(this.rest);
                  Object match$160 = scrut$138;
                  if (MlsRuntime.same(match$160, true)) {
                    tmp$148 = this.take();
                    this.context.weakerArm(tmp$148);
                    lbl$161: while (true) {
                      Boolean scrut$162 = null;
                      scrut$162 = this.boundary();
                      Object match$163 = scrut$162;
                      if (MlsRuntime.same(match$163, false)) {
                        MlsRuntime.discard(this.take());
                        continue lbl$161;
                      }
                      else {
                      }
                      break;
                    }
                    continue lbl$130;
                  }
                  else {
                    more$128 = false;
                    continue lbl$130;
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
      tmp$129 = ((scala.collection.SeqOps) (this.rest)).appendedAll(saved$126);
      this.rest = ((scala.collection.immutable.List) (tmp$129));
      return acc$127;
    }
    private scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> aligned() {
      Boolean scrut$164 = null;
      hkmc2.syntax.Stroken scrut$165 = null;
      scrut$164 = this.rest.isEmpty();
      Object match$166 = scrut$164;
      if (MlsRuntime.same(match$166, false)) {
        scrut$165 = this.rest.head()._1();
        Object match$167 = scrut$165;
        if (match$167 instanceof hkmc2.syntax.NEWLINE$) {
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
    private Boolean continues(hkmc2.syntax.descent.Kind grammar$168) {
      hkmc2.syntax.Stroken scrut$169 = null;
      hkmc2.syntax.Stroken t$170 = null;
      scala.Option tmp$171 = null;
      scala.Option tmp$172 = null;
      scrut$169 = this.rest.head()._1();
      Object match$173 = scrut$169;
      if (match$173 instanceof hkmc2.syntax.NEWLINE$) {
        t$170 = ((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1()));
        tmp$171 = grammar$168.start(t$170);
        Object match$174 = tmp$171.isEmpty();
        if (MlsRuntime.same(match$174, true)) {
          tmp$172 = GrammarModule.Grammar.statement.start(t$170);
          return tmp$172.isEmpty();
        }
        else {
          return false;
        }
      }
      else {
        return true;
      }
    }
    private Boolean extendsAt(hkmc2.syntax.Tree acc$175, scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> tokens$176, hkmc2.syntax.descent.Kind grammar$177, Integer power$178) {
      hkmc2.syntax.Stroken t$179 = null;
      scala.Option choice$180 = null;
      Boolean scrut$181 = null;
      Integer tmp$182 = null;
      t$179 = tokens$176.head()._1();
      choice$180 = grammar$177.nextAfter(acc$175, tokens$176);
      scrut$181 = choice$180.isDefined();
      Object match$183 = scrut$181;
      if (MlsRuntime.same(match$183, true)) {
        tmp$182 = ((hkmc2.syntax.descent.Production) (choice$180.get())).leftPower(t$179);
        return (tmp$182 > power$178);
      }
      else {
        return false;
      }
    }
    private hkmc2.syntax.Tree read(hkmc2.syntax.descent.Production rule$184, scala.Option<hkmc2.syntax.Tree> lhs$185) {
      scala.Tuple2 head$186 = null;
      Boolean scrut$187 = null;
      hkmc2.syntax.descent.Parts parts$188 = null;
      Object i$189 = null;
      scala.collection.immutable.List tmp$190 = null;
      scala.collection.immutable.List tmp$191 = null;
      head$186 = this.take();
      scrut$187 = rule$184.inside().isDefined();
      Object match$192 = scrut$187;
      if (MlsRuntime.same(match$192, true)) {
        tmp$190 = this.context.contents(((hkmc2.syntax.Stroken) (head$186._1())));
        tmp$191 = this.items(tmp$190, rule$184.inside().get(), false, true, 0);
      }
      else {
        tmp$191 = ((scala.collection.immutable.List) (scala.collection.immutable.Nil$.MODULE$));
      }
      parts$188 = new hkmc2.syntax.descent.Parts(head$186, lhs$185, tmp$191, rule$184.size());
      i$189 = 0;
      lbl$193: while (true) {
        Object scrut$194 = null;
        hkmc2.syntax.descent.Step step$195 = null;
        Integer p$196 = null;
        Boolean scrut$197 = null;
        Boolean scrut$198 = null;
        Boolean tmp$199 = null;
        hkmc2.syntax.Tree tmp$200 = null;
        Object tmp$201 = null;
        scrut$194 = (((Number) (i$189)).doubleValue() < rule$184.size());
        Object match$202 = scrut$194;
        if (MlsRuntime.same(match$202, true)) {
          step$195 = rule$184.step(((Integer) (i$189)));
          p$196 = rule$184.rightPower(((hkmc2.syntax.Stroken) (head$186._1())), step$195);
          scrut$197 = step$195.marker().isDefined();
          Object match$203 = scrut$197;
          if (MlsRuntime.same(match$203, true)) {
            MlsRuntime.discard(this.clause(step$195, head$186, p$196, parts$188, ((Integer) (i$189))));
          }
          else {
            scrut$198 = step$195.optional();
            Object match$204 = scrut$198;
            if (MlsRuntime.same(match$204, false)) {
              tmp$200 = this.operand(step$195.kind(), p$196, head$186);
              parts$188.put(((Integer) (i$189)), head$186, tmp$200);
            }
            else {
              tmp$199 = this.canStart(step$195.kind());
              Object match$205 = tmp$199;
              if (MlsRuntime.same(match$205, true)) {
                tmp$200 = this.operand(step$195.kind(), p$196, head$186);
                parts$188.put(((Integer) (i$189)), head$186, tmp$200);
              }
              else {
              }
            }
          }
          tmp$201 = MlsRuntime.add(i$189, 1);
          i$189 = tmp$201;
          continue lbl$193;
        }
        else {
        }
        break;
      }
      return this.context.finish(rule$184, parts$188);
    }
    private Boolean canStart(hkmc2.syntax.descent.Kind grammar$206) {
      Boolean scrut$207 = null;
      scala.Option tmp$208 = null;
      scrut$207 = this.boundary();
      Object match$209 = scrut$207;
      if (MlsRuntime.same(match$209, true)) {
        return false;
      }
      else {
        tmp$208 = grammar$206.start(this.rest.head()._1());
        return tmp$208.isDefined();
      }
    }
    private hkmc2.syntax.Tree operand(hkmc2.syntax.descent.Kind grammar$210, Integer power$211, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> after$212) {
      Boolean scrut$213 = null;
      Boolean scrut$214 = null;
      hkmc2.syntax.Stroken scrut$215 = null;
      Boolean scrut$216 = null;
      scala.Option tmp$217 = null;
      scrut$213 = this.rest.isEmpty();
      Object match$218 = scrut$213;
      if (MlsRuntime.same(match$218, false)) {
        scrut$215 = this.rest.head()._1();
        Object match$219 = scrut$215;
        if (match$219 instanceof hkmc2.syntax.NEWLINE$) {
          tmp$217 = grammar$210.start(((hkmc2.syntax.Stroken) (((scala.Tuple2) (((scala.collection.immutable.List) (this.rest.tail())).head()))._1())));
          scrut$214 = tmp$217.isDefined();
          Object match$220 = scrut$214;
          if (MlsRuntime.same(match$220, true)) {
            MlsRuntime.discard(this.take());
          }
          else {
          }
        }
        else {
        }
      }
      scrut$216 = this.boundary();
      Object match$221 = scrut$216;
      if (MlsRuntime.same(match$221, true)) {
        return this.context.expected(grammar$210.name(), this.rest, after$212);
      }
      else {
        return this.parse(grammar$210, power$211);
      }
    }
    private MlsRuntime.Unit clause(hkmc2.syntax.descent.Step step$222, scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc> head$223, Integer power$224, hkmc2.syntax.descent.Parts parts$225, Integer i$226) {
      scala.collection.immutable.List at$227 = null;
      Boolean scrut$228 = null;
      scala.Tuple2 marker$229 = null;
      Boolean scrut$230 = null;
      Boolean scrut$231 = null;
      hkmc2.syntax.Tree tmp$232 = null;
      hkmc2.syntax.Tree tmp$233 = null;
      at$227 = this.aligned();
      scrut$228 = at$227.isEmpty();
      $03c3$0024x$234: {
        Object match$235 = scrut$228;
        if (MlsRuntime.same(match$235, false)) {
          scrut$230 = step$222.accepts(((hkmc2.syntax.Stroken) (((scala.Tuple2) (at$227.head()))._1())));
          Object match$236 = scrut$230;
          if (MlsRuntime.same(match$236, true)) {
            this.rest = at$227;
            marker$229 = this.take();
            tmp$233 = this.operand(step$222.kind(), power$224, marker$229);
            parts$225.put(i$226, marker$229, tmp$233);
            break $03c3$0024x$234;
          }
          else {
          }
        }
        scrut$231 = step$222.optional();
        Object match$237 = scrut$231;
        if (MlsRuntime.same(match$237, false)) {
          tmp$232 = this.context.missingClause(step$222.marker().get(), at$227, parts$225);
          parts$225.put(i$226, head$223, tmp$232);
        }
        else {
        }
      }
      return MlsRuntime.Unit.INSTANCE;
    }
    public scala.collection.immutable.List<hkmc2.syntax.Tree> program(scala.collection.immutable.List<scala.Tuple2<hkmc2.syntax.Stroken, hkmc2.Loc>> input$238) {
      return this.items(input$238, GrammarModule.Grammar.statement, false, false, 0);
    }
  }
  public static void $init() {}
  public static final Object $result = $entry();
  private static Object $entry() {
    GrammarModule.$init();
    Object Decent$239 = null;
    return MlsRuntime.Unit.INSTANCE;
  }
}
